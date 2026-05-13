import pool from '../config/db.js';

const addIncome = async ({
  childId,
  boxId,
  category,
  amount,
  comment,
  operationDate
}) => {
  const parsedChildId = Number(childId);
  const parsedBoxId = Number(boxId);
  const parsedAmount = Number(amount);

  if (Number.isNaN(parsedChildId) || parsedChildId <= 0) {
    throw new Error('Invalid child ID');
  }

  if (Number.isNaN(parsedBoxId) || parsedBoxId <= 0) {
    throw new Error('Invalid box ID');
  }

  if (!category || typeof category !== 'string') {
    throw new Error('Category is required');
  }

  if (Number.isNaN(parsedAmount) || parsedAmount <= 0) {
    throw new Error('Amount must be greater than 0');
  }

  const client = await pool.connect();

  try {
    await client.query('BEGIN');

    const boxResult = await client.query(
      `
      SELECT id, child_id, current_amount
      FROM money_boxes
      WHERE id = $1 AND child_id = $2
      `,
      [parsedBoxId, parsedChildId]
    );

    if (boxResult.rows.length === 0) {
      throw new Error('Box not found');
    }

    const updatedBox = await client.query(
  `
  UPDATE money_boxes
  SET current_amount = current_amount + $1
  WHERE id = $2
  RETURNING id, child_id, title, box_type, target_amount, current_amount, is_completed, created_at
  `,
  [parsedAmount, parsedBoxId]
);

    const transactionResult = await client.query(
      `
      INSERT INTO transactions (
        child_id,
        box_id,
        type,
        category,
        amount,
        comment,
        operation_date
      )
      VALUES ($1, $2, 'income', $3, $4, $5, $6)
      RETURNING id, child_id, box_id, type, category, amount, comment, operation_date, created_at
      `,
      [
        parsedChildId,
        parsedBoxId,
        category.trim(),
        parsedAmount,
        comment || null,
        operationDate
      ]
    );

    await client.query(
      `
      UPDATE pet_state
      SET mood = 'happy',
          food_points = food_points + 1
      WHERE child_id = $1
      `,
      [parsedChildId]
    );

    await client.query('COMMIT');

    return {
      transaction: transactionResult.rows[0],
      box: updatedBox.rows[0]
    };
  } catch (error) {
    await client.query('ROLLBACK');
    throw error;
  } finally {
    client.release();
  }
};

const addExpense = async ({
  childId,
  boxId,
  category,
  amount,
  comment,
  operationDate
}) => {
  const parsedChildId = Number(childId);
  const parsedBoxId = Number(boxId);
  const parsedAmount = Number(amount);

  if (Number.isNaN(parsedChildId) || parsedChildId <= 0) {
    throw new Error('Invalid child ID');
  }

  if (Number.isNaN(parsedBoxId) || parsedBoxId <= 0) {
    throw new Error('Invalid box ID');
  }

  if (!category || typeof category !== 'string') {
    throw new Error('Category is required');
  }

  if (Number.isNaN(parsedAmount) || parsedAmount <= 0) {
    throw new Error('Amount must be greater than 0');
  }

  const client = await pool.connect();

  try {
    await client.query('BEGIN');

    const boxResult = await client.query(
      `
      SELECT id, child_id, current_amount
      FROM money_boxes
      WHERE id = $1 AND child_id = $2
      `,
      [parsedBoxId, parsedChildId]
    );

    if (boxResult.rows.length === 0) {
      throw new Error('Box not found');
    }

    const currentAmount = Number(boxResult.rows[0].current_amount);

    if (parsedAmount > currentAmount) {
      throw new Error('Insufficient funds: expense exceeds current balance');
    }

    const updatedBox = await client.query(
      `
      UPDATE money_boxes
      SET current_amount = current_amount - $1
      WHERE id = $2
      RETURNING id, child_id, title, box_type, target_amount, current_amount, is_completed, created_at
      `,
      [parsedAmount, parsedBoxId]
    );

    const transactionResult = await client.query(
      `
      INSERT INTO transactions (
        child_id,
        box_id,
        type,
        category,
        amount,
        comment,
        operation_date
      )
      VALUES ($1, $2, 'expense', $3, $4, $5, $6)
      RETURNING id, child_id, box_id, type, category, amount, comment, operation_date, created_at
      `,
      [
        parsedChildId,
        parsedBoxId,
        category.trim(),
        parsedAmount,
        comment || null,
        operationDate
      ]
    );

    await client.query('COMMIT');

    return {
      transaction: transactionResult.rows[0],
      box: updatedBox.rows[0]
    };
  } catch (error) {
    await client.query('ROLLBACK');
    throw error;
  } finally {
    client.release();
  }
};

const getRecentTransactionsByChildId = async (childId) => {
  const parsedChildId = Number(childId);

  if (Number.isNaN(parsedChildId) || parsedChildId <= 0) {
    throw new Error('Invalid child ID');
  }

  const childCheck = await pool.query(
    'SELECT id FROM children WHERE id = $1',
    [parsedChildId]
  );

  if (childCheck.rows.length === 0) {
    throw new Error('Child not found');
  }

  const result = await pool.query(
    `
    SELECT
      t.id,
      t.child_id,
      t.box_id,
      t.type,
      t.category,
      t.amount,
      t.comment,
      t.operation_date,
      t.created_at,
      mb.title AS box_title,
      mb.box_type
    FROM transactions t
    LEFT JOIN money_boxes mb ON mb.id = t.box_id
    WHERE t.child_id = $1
    ORDER BY t.created_at DESC
    LIMIT 5
    `,
    [parsedChildId]
  );

  return result.rows.map((row) => ({
    id: row.id,
    childId: row.child_id,
    boxId: row.box_id,
    transactionType: row.type,
    category: row.category,
    amount: Number(row.amount),
    comment: row.comment,
    operationDate: row.operation_date,
    createdAt: row.created_at,
    boxTitle: row.box_title,
    boxType: row.box_type
  }));
};

const getAllTransactionsByChildId = async (childId) => {
  const parsedChildId = Number(childId);

  if (Number.isNaN(parsedChildId) || parsedChildId <= 0) {
    throw new Error('Invalid child ID');
  }

  const childCheck = await pool.query(
    'SELECT id FROM children WHERE id = $1',
    [parsedChildId]
  );

  if (childCheck.rows.length === 0) {
    throw new Error('Child not found');
  }

  const result = await pool.query(
    `
    SELECT
      t.id,
      t.child_id,
      t.box_id,
      t.type,
      t.category,
      t.amount,
      t.comment,
      t.operation_date,
      t.created_at,
      mb.title AS box_title,
      mb.box_type
    FROM transactions t
    LEFT JOIN money_boxes mb ON mb.id = t.box_id
    WHERE t.child_id = $1
    ORDER BY t.created_at DESC
    `,
    [parsedChildId]
  );

  return result.rows.map((row) => ({
    id: row.id,
    childId: row.child_id,
    boxId: row.box_id,
    transactionType: row.type,
    category: row.category,
    amount: Number(row.amount),
    comment: row.comment,
    operationDate: row.operation_date,
    createdAt: row.created_at,
    boxTitle: row.box_title,
    boxType: row.box_type
  }));
};

export default {
  getAllTransactionsByChildId,
  addIncome,
  addExpense,
  getRecentTransactionsByChildId
};
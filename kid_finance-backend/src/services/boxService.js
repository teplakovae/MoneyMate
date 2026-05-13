import pool from '../config/db.js';

const createBox = async ({ childId, title, targetAmount }) => {
  const parsedChildId = Number(childId);
  const parsedTargetAmount = Number(targetAmount);

  if (Number.isNaN(parsedChildId) || parsedChildId <= 0) {
    throw new Error('Invalid child ID');
  }

  if (!title || typeof title !== 'string' || title.trim().length < 2) {
    throw new Error('Box title must be at least 2 characters long');
  }

  if (Number.isNaN(parsedTargetAmount) || parsedTargetAmount <= 0) {
    throw new Error('Target amount must be greater than 0');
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
    INSERT INTO money_boxes (child_id, title, box_type, target_amount, current_amount, is_completed)
    VALUES ($1, $2, 'goal', $3, 0, FALSE)
    RETURNING id, child_id, title, box_type, target_amount, current_amount, is_completed, created_at
    `,
    [parsedChildId, title.trim(), parsedTargetAmount]
  );

  await pool.query(
    `
    UPDATE pet_state
    SET mood = 'happy',
        food_points = food_points + 1
    WHERE child_id = $1
    `,
    [parsedChildId]
  );

  const box = result.rows[0];

  return {
    id: box.id,
    childId: box.child_id,
    title: box.title,
    boxType: box.box_type,
    targetAmount: box.target_amount ? Number(box.target_amount) : null,
    currentAmount: Number(box.current_amount),
    isCompleted: box.is_completed,
    createdAt: box.created_at
  };
};

const getBoxesByChildId = async (childId) => {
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
    SELECT id, child_id, title, box_type, target_amount, current_amount, is_completed, created_at
    FROM money_boxes
    WHERE child_id = $1
    ORDER BY 
      CASE WHEN box_type = 'safe' THEN 0 ELSE 1 END,
      created_at DESC
    `,
    [parsedChildId]
  );

  const boxes = result.rows.map((box) => {
    const targetAmount = box.target_amount ? Number(box.target_amount) : null;
    const currentAmount = Number(box.current_amount);

    let progressPercent = null;

    if (box.box_type === 'goal' && targetAmount && targetAmount > 0) {
      progressPercent = Number(Math.min((currentAmount / targetAmount) * 100, 100).toFixed(2));
    }

    return {
      id: box.id,
      childId: box.child_id,
      title: box.title,
      boxType: box.box_type,
      targetAmount,
      currentAmount,
      isCompleted: box.is_completed,
      progressPercent,
      createdAt: box.created_at
    };
  });

  return boxes;
};

const getSafeBoxByChildId = async (childId) => {
  const result = await pool.query(
    `
    SELECT id, child_id, title, box_type, target_amount, current_amount, is_completed, created_at
    FROM money_boxes
    WHERE child_id = $1 AND box_type = 'safe'
    LIMIT 1
    `,
    [childId]
  );

  if (result.rows.length === 0) {
    throw new Error('Safe box not found');
  }

  return result.rows[0];
};

const deleteBoxById = async (boxId) => {
  const parsedBoxId = Number(boxId);

  if (Number.isNaN(parsedBoxId) || parsedBoxId <= 0) {
    throw new Error('Invalid box ID');
  }

  const boxCheck = await pool.query(
    `
    SELECT id, box_type, title, target_amount, current_amount
    FROM money_boxes
    WHERE id = $1
    `,
    [parsedBoxId]
  );

  if (boxCheck.rows.length === 0) {
    throw new Error('Box not found');
  }

  const box = boxCheck.rows[0];

  if (box.box_type === 'safe') {
    throw new Error('Safe box cannot be deleted');
  }

  const targetAmount = Number(box.target_amount);
  const currentAmount = Number(box.current_amount);

  if (currentAmount >= targetAmount) {
    await pool.query(
      `
      UPDATE money_boxes
      SET is_completed = TRUE
      WHERE id = $1
      `,
      [parsedBoxId]
    );

    return {
      id: box.id,
      title: box.title,
      archived: true
    };
  }

  await pool.query(
    `
    DELETE FROM money_boxes
    WHERE id = $1
    `,
    [parsedBoxId]
  );

  return {
    id: box.id,
    title: box.title,
    archived: false
  };
};

export default {
  createBox,
  getBoxesByChildId,
  getSafeBoxByChildId,
  deleteBoxById
};
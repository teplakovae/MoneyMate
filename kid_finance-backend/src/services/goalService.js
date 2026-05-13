import pool from '../config/db.js';
import transactionService from './transactionService.js';

const createGoal = async ({ childId, title, targetAmount }) => {
  const parsedChildId = Number(childId);
  const parsedTargetAmount = Number(targetAmount);

  if (Number.isNaN(parsedChildId) || parsedChildId <= 0) {
    throw new Error('Invalid child ID');
  }

  if (!title || typeof title !== 'string' || title.trim().length < 2) {
    throw new Error('Goal title must be at least 2 characters long');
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
    INSERT INTO savings_goals (child_id, title, target_amount)
    VALUES ($1, $2, $3)
    RETURNING id, child_id, title, target_amount, is_completed, created_at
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

  return {
    id: result.rows[0].id,
    childId: result.rows[0].child_id,
    title: result.rows[0].title,
    targetAmount: Number(result.rows[0].target_amount),
    isCompleted: result.rows[0].is_completed,
    createdAt: result.rows[0].created_at
  };
};

const getGoalsByChildId = async (childId) => {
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

  const balance = await transactionService.getChildBalance(parsedChildId);

  const result = await pool.query(
    `
    SELECT id, child_id, title, target_amount, is_completed, created_at
    FROM savings_goals
    WHERE child_id = $1
    ORDER BY created_at DESC
    `,
    [parsedChildId]
  );

  const goals = result.rows.map((goal) => {
    const targetAmount = Number(goal.target_amount);
    const progressAmount = Math.min(balance, targetAmount);
    const progressPercent =
      targetAmount > 0 ? Math.min((progressAmount / targetAmount) * 100, 100) : 0;

    return {
      id: goal.id,
      childId: goal.child_id,
      title: goal.title,
      targetAmount,
      isCompleted: balance >= targetAmount,
      createdAt: goal.created_at,
      progressAmount,
      progressPercent: Number(progressPercent.toFixed(2))
    };
  });

  return {
    balance,
    goals
  };
};

export default {
  createGoal,
  getGoalsByChildId
};
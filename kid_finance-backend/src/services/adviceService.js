import pool from '../config/db.js';

const advices = [
  'Откладывай часть денег сразу после получения.',
  'Сначала подумай, нужна ли тебе эта покупка.',
  'Если копить понемногу, цель станет ближе.',
  'Сравнивай цены перед покупкой.',
  'Планируй, на что хочешь накопить заранее.',
  'Не трать все сразу — оставляй часть на важное.',
  'Даже маленькие накопления со временем становятся большими.',
  'Перед покупкой спроси себя: это желание или необходимость?'
];

const getRandomAdviceForChild = async (childId) => {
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

  const text = advices[Math.floor(Math.random() * advices.length)];

  const insertResult = await pool.query(
    `
    INSERT INTO advice_history (child_id, advice_text)
    VALUES ($1, $2)
    RETURNING id, child_id, advice_text, created_at
    `,
    [parsedChildId, text]
  );

  const row = insertResult.rows[0];

  return {
    id: row.id,
    childId: row.child_id,
    text: row.advice_text,
    createdAt: row.created_at
  };
};

const getAdviceHistoryByChildId = async (childId) => {
  const parsedChildId = Number(childId);

  if (Number.isNaN(parsedChildId) || parsedChildId <= 0) {
    throw new Error('Invalid child ID');
  }

  const result = await pool.query(
    `
    SELECT id, child_id, advice_text, created_at
    FROM advice_history
    WHERE child_id = $1
    ORDER BY created_at DESC
    `,
    [parsedChildId]
  );

  return result.rows.map((row) => ({
    id: row.id,
    childId: row.child_id,
    text: row.advice_text,
    createdAt: row.created_at
  }));
};

export default {
  getRandomAdviceForChild,
  getAdviceHistoryByChildId
};
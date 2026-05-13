import pool from '../config/db.js';

const generateInviteCode = () => {
  const chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789';
  let result = '';
  for (let i = 0; i < 8; i++) {
    result += chars.charAt(Math.floor(Math.random() * chars.length));
  }
  return result;
};

const registerChild = async ({ name, age, avatarId }) => {
  const parsedAge = Number(age);
  const parsedAvatarId = Number(avatarId) || 1;

  if (!name || typeof name !== 'string' || name.trim().length < 2) {
    throw new Error('Name must be at least 2 characters long');
  }

  if (Number.isNaN(parsedAge) || parsedAge < 3 || parsedAge > 18) {
    throw new Error('Age must be between 3 and 18');
  }

  let inviteCode = generateInviteCode();

  let existingCodeCheck = await pool.query(
    'SELECT id FROM children WHERE invite_code = $1',
    [inviteCode]
  );

  while (existingCodeCheck.rows.length > 0) {
    inviteCode = generateInviteCode();
    existingCodeCheck = await pool.query(
      'SELECT id FROM children WHERE invite_code = $1',
      [inviteCode]
    );
  }

  const client = await pool.connect();

  try {
    await client.query('BEGIN');

    const childResult = await client.query(
      `
      INSERT INTO children (name, age, avatar_id, invite_code)
      VALUES ($1, $2, $3, $4)
      RETURNING id, name, age, avatar_id, invite_code, created_at
      `,
      [name.trim(), parsedAge, parsedAvatarId, inviteCode]
    );

    const child = childResult.rows[0];

    await client.query(
      `
      INSERT INTO money_boxes (child_id, title, box_type, target_amount, current_amount, is_completed)
      VALUES ($1, 'Сейф', 'safe', NULL, 0, FALSE)
      `,
      [child.id]
    );

    await client.query(
      `
      INSERT INTO pet_state (child_id, mood, food_points)
      VALUES ($1, 'happy', 0)
      `,
      [child.id]
    );

    await client.query('COMMIT');

    return {
      id: child.id,
      name: child.name,
      age: child.age,
      avatarId: child.avatar_id,
      inviteCode: child.invite_code,
      createdAt: child.created_at
    };
  } catch (error) {
    await client.query('ROLLBACK');
    throw error;
  } finally {
    client.release();
  }
};

const getChildById = async (childId) => {
  const parsedChildId = Number(childId);

  if (Number.isNaN(parsedChildId) || parsedChildId <= 0) {
    throw new Error('Invalid child ID');
  }

  const result = await pool.query(
    `
    SELECT id, name, age, avatar_id, invite_code, created_at
    FROM children
    WHERE id = $1
    `,
    [parsedChildId]
  );

  if (result.rows.length === 0) {
    throw new Error('Child not found');
  }

  const child = result.rows[0];

  return {
    id: child.id,
    name: child.name,
    age: child.age,
    avatarId: child.avatar_id,
    inviteCode: child.invite_code,
    createdAt: child.created_at
  };
};

export default {
  registerChild,
  getChildById
};
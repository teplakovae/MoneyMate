import pool from '../config/db.js';

const registerParent = async ({ name, familyRole }) => {
  if (!name || typeof name !== 'string' || name.trim().length < 2) {
    throw new Error('Parent name must be at least 2 characters long');
  }

  if (!familyRole || typeof familyRole !== 'string') {
    throw new Error('Family role is required');
  }

  const allowedRoles = [
    'мама',
    'папа',
    'бабушка',
    'дедушка',
    'тетя',
    'дядя',
    'брат',
    'сестра'
  ];

  if (!allowedRoles.includes(familyRole.trim().toLowerCase())) {
    throw new Error('Invalid family role');
  }

  const result = await pool.query(
    `
    INSERT INTO parents (name, family_role)
    VALUES ($1, $2)
    RETURNING id, name, family_role, created_at
    `,
    [name.trim(), familyRole.trim().toLowerCase()]
  );

  const parent = result.rows[0];

  return {
    id: parent.id,
    name: parent.name,
    familyRole: parent.family_role,
    createdAt: parent.created_at
  };
};

const connectParentToChild = async ({ parentId, inviteCode }) => {
  const parsedParentId = Number(parentId);

  if (Number.isNaN(parsedParentId) || parsedParentId <= 0) {
    throw new Error('Invalid parent ID');
  }

  if (!inviteCode || typeof inviteCode !== 'string') {
    throw new Error('Invite code is required');
  }

  const parentCheck = await pool.query(
    'SELECT id FROM parents WHERE id = $1',
    [parsedParentId]
  );

  if (parentCheck.rows.length === 0) {
    throw new Error('Parent not found');
  }

  const childResult = await pool.query(
    `
    SELECT id, name, age, invite_code, avatar_id, created_at
    FROM children
    WHERE invite_code = $1
    `,
    [inviteCode.trim()]
  );

  if (childResult.rows.length === 0) {
    throw new Error('Child with this invite code not found');
  }

  const child = childResult.rows[0];

  await pool.query(
    `
    INSERT INTO parent_children (parent_id, child_id)
    VALUES ($1, $2)
    ON CONFLICT (parent_id, child_id) DO NOTHING
    `,
    [parsedParentId, child.id]
  );

  return {
    id: child.id,
    name: child.name,
    age: child.age,
    inviteCode: child.invite_code,
    avatarId: child.avatar_id,
    createdAt: child.created_at
  };
};

const getChildrenByParentId = async (parentId) => {
  const parsedParentId = Number(parentId);

  if (Number.isNaN(parsedParentId) || parsedParentId <= 0) {
    throw new Error('Invalid parent ID');
  }

  const result = await pool.query(
    `
    SELECT
      c.id,
      c.name,
      c.age,
      c.invite_code,
      c.avatar_id,
      c.created_at
    FROM parent_children pc
    JOIN children c ON c.id = pc.child_id
    WHERE pc.parent_id = $1
    ORDER BY pc.created_at DESC
    `,
    [parsedParentId]
  );

  return result.rows.map((child) => ({
    id: child.id,
    name: child.name,
    age: child.age,
    inviteCode: child.invite_code,
    avatarId: child.avatar_id,
    createdAt: child.created_at
  }));
};

export default {
  registerParent,
  connectParentToChild,
  getChildrenByParentId
};
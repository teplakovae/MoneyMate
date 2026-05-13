import pool from '../config/db.js';

const getPetState = async (childId) => {
  const parsedChildId = Number(childId);

  if (Number.isNaN(parsedChildId) || parsedChildId <= 0) {
    throw new Error('Invalid child ID');
  }

  const result = await pool.query(
    `
    SELECT id, child_id, mood, food_points
    FROM pet_state
    WHERE child_id = $1
    `,
    [parsedChildId]
  );

  if (result.rows.length === 0) {
    throw new Error('Pet state not found');
  }

  const petState = result.rows[0];

  return {
    id: petState.id,
    childId: petState.child_id,
    mood: petState.mood,
    foodPoints: petState.food_points
  };
};

const feedPet = async (childId) => {
  const parsedChildId = Number(childId);

  if (Number.isNaN(parsedChildId) || parsedChildId <= 0) {
    throw new Error('Invalid child ID');
  }

  const result = await pool.query(
    `
    UPDATE pet_state
    SET mood = 'happy',
        food_points = food_points + 1
    WHERE child_id = $1
    RETURNING id, child_id, mood, food_points
    `,
    [parsedChildId]
  );

  if (result.rows.length === 0) {
    throw new Error('Pet state not found');
  }

  const petState = result.rows[0];

  return {
    id: petState.id,
    childId: petState.child_id,
    mood: petState.mood,
    foodPoints: petState.food_points
  };
};

export default {
  getPetState,
  feedPet
};
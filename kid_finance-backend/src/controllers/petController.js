import petService from '../services/petService.js';

const getPetState = async (req, res) => {
  try {
    const petState = await petService.getPetState(req.params.id);

    res.status(200).json({
      message: 'Pet state fetched successfully',
      petState
    });
  } catch (error) {
    res.status(400).json({
      message: error.message || 'Failed to fetch pet state'
    });
  }
};

const feedPet = async (req, res) => {
  try {
    const petState = await petService.feedPet(req.params.id);

    res.status(200).json({
      message: 'Pet fed successfully',
      petState
    });
  } catch (error) {
    res.status(400).json({
      message: error.message || 'Failed to feed pet'
    });
  }
};

export default {
  getPetState,
  feedPet
};
import boxService from '../services/boxService.js';

const createBox = async (req, res) => {
  try {
    const box = await boxService.createBox(req.body);

    res.status(201).json({
      message: 'Box created successfully',
      box
    });
  } catch (error) {
    res.status(400).json({
      message: error.message || 'Failed to create box'
    });
  }
};

const getBoxesByChildId = async (req, res) => {
  try {
    const boxes = await boxService.getBoxesByChildId(req.params.id);

    res.status(200).json({
      message: 'Boxes fetched successfully',
      boxes
    });
  } catch (error) {
    res.status(400).json({
      message: error.message || 'Failed to fetch boxes'
    });
  }
};

const deleteBoxById = async (req, res) => {
  try {
    const deletedBox = await boxService.deleteBoxById(req.params.id);

    res.status(200).json({
      message: 'Box deleted successfully',
      deletedBox
    });
  } catch (error) {
    res.status(400).json({
      message: error.message || 'Failed to delete box'
    });
  }
};

export default {
  createBox,
  getBoxesByChildId,
  deleteBoxById
};
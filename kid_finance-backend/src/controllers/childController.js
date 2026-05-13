import childService from '../services/childService.js';

const registerChild = async (req, res) => {
  try {
    const child = await childService.registerChild(req.body);

    res.status(201).json({
      message: 'Child registered successfully',
      child
    });
  } catch (error) {
    res.status(400).json({
      message: error.message || 'Failed to register child'
    });
  }
};

const getChildById = async (req, res) => {
  try {
    const child = await childService.getChildById(req.params.id);

    res.status(200).json({
      message: 'Child fetched successfully',
      child
    });
  } catch (error) {
    res.status(400).json({
      message: error.message || 'Failed to fetch child'
    });
  }
};

export default {
  registerChild,
  getChildById
};
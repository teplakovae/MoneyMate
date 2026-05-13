import parentService from '../services/parentService.js';

const registerParent = async (req, res) => {
  try {
    const parent = await parentService.registerParent(req.body);

    res.status(201).json({
      message: 'Parent registered successfully',
      parent
    });
  } catch (error) {
    res.status(400).json({
      message: error.message || 'Failed to register parent'
    });
  }
};

const connectParentToChild = async (req, res) => {
  try {
    const child = await parentService.connectParentToChild(req.body);

    res.status(200).json({
      message: 'Child connected successfully',
      child
    });
  } catch (error) {
    res.status(400).json({
      message: error.message || 'Failed to connect child'
    });
  }
};

const getChildrenByParentId = async (req, res) => {
  try {
    const children = await parentService.getChildrenByParentId(req.params.parentId);

    res.status(200).json({
      message: 'Children fetched successfully',
      children
    });
  } catch (error) {
    res.status(400).json({
      message: error.message || 'Failed to fetch children'
    });
  }
};

export default {
  registerParent,
  connectParentToChild,
  getChildrenByParentId
};
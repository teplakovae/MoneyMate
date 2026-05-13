import adviceService from '../services/adviceService.js';

const getRandomAdviceForChild = async (req, res) => {
  try {
    const advice = await adviceService.getRandomAdviceForChild(req.params.id);

    res.status(200).json({
      message: 'Advice fetched successfully',
      advice
    });
  } catch (error) {
    res.status(400).json({
      message: error.message || 'Failed to fetch advice'
    });
  }
};

const getAdviceHistoryByChildId = async (req, res) => {
  try {
    const adviceHistory = await adviceService.getAdviceHistoryByChildId(req.params.id);

    res.status(200).json({
      message: 'Advice history fetched successfully',
      adviceHistory
    });
  } catch (error) {
    res.status(400).json({
      message: error.message || 'Failed to fetch advice history'
    });
  }
};

export default {
  getRandomAdviceForChild,
  getAdviceHistoryByChildId
};
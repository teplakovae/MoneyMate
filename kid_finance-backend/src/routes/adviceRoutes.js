import express from 'express';
import adviceController from '../controllers/adviceController.js';

const router = express.Router();

router.get('/:id', adviceController.getRandomAdviceForChild);
router.get('/:id/history', adviceController.getAdviceHistoryByChildId);

export default router;
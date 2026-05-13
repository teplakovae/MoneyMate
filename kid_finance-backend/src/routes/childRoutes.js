import express from 'express';
import childController from '../controllers/childController.js';
import boxController from '../controllers/boxController.js';
import petController from '../controllers/petController.js';
import adviceController from '../controllers/adviceController.js';
import transactionController from '../controllers/transactionController.js';

const router = express.Router();

router.post('/register', childController.registerChild);
router.get('/:id', childController.getChildById);

router.get('/:id/boxes', boxController.getBoxesByChildId);

router.get('/:id/pet', petController.getPetState);
router.post('/:id/feed', petController.feedPet);

router.get('/:id/advice', adviceController.getRandomAdviceForChild);
router.get('/:id/advice-history', adviceController.getAdviceHistoryByChildId);

router.get('/:id/recent-transactions', transactionController.getRecentTransactionsByChildId);
router.get('/:id/all-transactions', transactionController.getAllTransactionsByChildId);

export default router;
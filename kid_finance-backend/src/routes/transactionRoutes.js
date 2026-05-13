import express from 'express';
import transactionController from '../controllers/transactionController.js';

const router = express.Router();

router.post('/income', transactionController.addIncome);
router.post('/expense', transactionController.addExpense);

export default router;
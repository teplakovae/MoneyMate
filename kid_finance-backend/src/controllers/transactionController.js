import transactionService from '../services/transactionService.js';

const addIncome = async (req, res) => {
  try {
    const result = await transactionService.addIncome(req.body);

    res.status(201).json({
      message: 'Income added successfully',
      transaction: result.transaction,
      box: result.box
    });
  } catch (error) {
    res.status(400).json({
      message: error.message || 'Failed to add income'
    });
  }
};

const addExpense = async (req, res) => {
  try {
    const result = await transactionService.addExpense(req.body);

    res.status(201).json({
      message: 'Expense added successfully',
      transaction: result.transaction,
      box: result.box
    });
  } catch (error) {
    res.status(400).json({
      message: error.message || 'Failed to add expense'
    });
  }
};

const getRecentTransactionsByChildId = async (req, res) => {
  try {
    const transactions = await transactionService.getRecentTransactionsByChildId(req.params.id);

    res.status(200).json({
      message: 'Recent transactions fetched successfully',
      transactions
    });
  } catch (error) {
    res.status(400).json({
      message: error.message || 'Failed to fetch recent transactions'
    });
  }
};

const getAllTransactionsByChildId = async (req, res) => {
  try {
    const transactions = await transactionService.getAllTransactionsByChildId(req.params.id);

    res.status(200).json({
      message: 'All transactions fetched successfully',
      transactions
    });
  } catch (error) {
    res.status(400).json({
      message: error.message || 'Failed to fetch all transactions'
    });
  }
};

export default {
  getAllTransactionsByChildId,
  addIncome,
  addExpense,
  getRecentTransactionsByChildId
};
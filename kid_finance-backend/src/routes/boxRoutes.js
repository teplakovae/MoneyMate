import express from 'express';
import boxController from '../controllers/boxController.js';

const router = express.Router();

router.post('/', boxController.createBox);
router.delete('/:id', boxController.deleteBoxById);

export default router;
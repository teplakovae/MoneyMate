import express from 'express';
import petController from '../controllers/petController.js';

const router = express.Router();

router.get('/:id', petController.getPetState);
router.post('/:id/feed', petController.feedPet);

export default router;
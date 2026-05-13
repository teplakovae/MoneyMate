import express from 'express';
import parentController from '../controllers/parentController.js';

const router = express.Router();

router.post('/register', parentController.registerParent);
router.post('/connect-child', parentController.connectParentToChild);
router.get('/:parentId/children', parentController.getChildrenByParentId);

export default router;
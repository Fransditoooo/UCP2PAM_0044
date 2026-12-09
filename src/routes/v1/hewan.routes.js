const express = require('express');
const router = express.Router();
const hewanController = require('../../controllers/hewan.controller');
const hewanVal = require('../../validations/hewan.validation');
const validate = require('../../middlewares/validate.middleware');
const authMiddleware = require('../../middlewares/auth.middleware');

// Seluruh CRUD hewan hanya boleh dieksekusi pengguna terautentikasi (JWT).
router.use(authMiddleware);

router.get('/', hewanController.getMany);
router.get('/:id', hewanVal.idParam, validate, hewanController.getOne);
router.post('/', hewanVal.createHewan, validate, hewanController.create);
router.put('/:id', hewanVal.updateHewan, validate, hewanController.update);
router.delete('/:id', hewanVal.idParam, validate, hewanController.remove);

module.exports = router;

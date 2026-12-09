const { body, param } = require('express-validator');

exports.idParam = [
  param('id').isInt({ min: 1 }).withMessage('ID hewan harus berupa angka positif'),
];

exports.createHewan = [
  body('nama')
    .trim()
    .notEmpty().withMessage('Nama hewan wajib diisi')
    .isLength({ max: 100 }).withMessage('Nama hewan maksimal 100 karakter'),
  body('jenis')
    .trim()
    .notEmpty().withMessage('Jenis hewan wajib diisi')
    .isLength({ max: 50 }).withMessage('Jenis hewan maksimal 50 karakter'),
  body('harga')
    .isNumeric().withMessage('Harga harus berupa angka')
    .custom((val) => Number(val) > 0).withMessage('Harga harus lebih dari 0'),
  body('tanggal_lahir')
    .isDate().withMessage('Format tanggal salah (YYYY-MM-DD)')
    .custom((val) => new Date(val) <= new Date())
    .withMessage('Tanggal lahir tidak boleh melewati hari ini'),
  body('status')
    .optional()
    .isIn(['tersedia', 'terjual']).withMessage('Status harus tersedia atau terjual'),
];

exports.updateHewan = [
  ...exports.idParam,
  body('nama')
    .optional()
    .trim()
    .notEmpty().withMessage('Nama hewan tidak boleh kosong')
    .isLength({ max: 100 }).withMessage('Nama hewan maksimal 100 karakter'),
  body('jenis')
    .optional()
    .trim()
    .notEmpty().withMessage('Jenis hewan tidak boleh kosong')
    .isLength({ max: 50 }).withMessage('Jenis hewan maksimal 50 karakter'),
  body('harga')
    .optional()
    .isNumeric().withMessage('Harga harus berupa angka')
    .custom((val) => Number(val) > 0).withMessage('Harga harus lebih dari 0'),
  body('tanggal_lahir')
    .optional()
    .isDate().withMessage('Format tanggal salah (YYYY-MM-DD)'),
  body('status')
    .optional()
    .isIn(['tersedia', 'terjual']).withMessage('Status harus tersedia atau terjual'),
];
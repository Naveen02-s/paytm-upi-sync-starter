const { Router } = require("express");
const { body, query } = require("express-validator");

const {
  createTransaction,
  getSummary,
  listTransactions,
} = require("../controllers/transactionController");
const { requireAuth } = require("../middleware/authMiddleware");
const { validateRequest } = require("../middleware/validateRequest");

const router = Router();

router.use(requireAuth);

router.post(
  "/",
  [
    body("senderName").trim().notEmpty().withMessage("Sender name is required"),
    body("amount").isFloat({ gt: 0 }).withMessage("Amount must be greater than zero"),
    body("transactionId").optional({ nullable: true }).isString(),
    body("provider").optional().isString(),
    body("source").isIn(["notification", "sms", "manual"]),
    body("receivedAt").isISO8601().withMessage("receivedAt must be ISO-8601"),
    body("rawMessage").optional().isString(),
  ],
  validateRequest,
  createTransaction,
);

router.get(
  "/",
  [
    query("range")
      .optional()
      .isIn(["daily", "monthly"])
      .withMessage("range must be daily or monthly"),
  ],
  validateRequest,
  listTransactions,
);

router.get(
  "/summary",
  [
    query("range")
      .optional()
      .isIn(["daily", "monthly"])
      .withMessage("range must be daily or monthly"),
  ],
  validateRequest,
  getSummary,
);

module.exports = router;

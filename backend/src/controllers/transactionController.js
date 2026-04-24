const Transaction = require("../models/Transaction");
const { emitTransactionCreated } = require("../services/socketService");
const { buildSummary, getRangeStart } = require("../services/transactionService");
const { createTransactionFingerprint } = require("../utils/transactionFingerprint");

function normalizeTransaction(transaction) {
  return {
    id: transaction._id,
    senderName: transaction.senderName,
    amount: transaction.amount,
    transactionId: transaction.transactionId,
    provider: transaction.provider,
    source: transaction.source,
    receivedAt: transaction.receivedAt,
    createdAt: transaction.createdAt,
  };
}

async function createTransaction(req, res, next) {
  try {
    const userId = req.auth.sub;
    const {
      senderName,
      amount,
      transactionId,
      receivedAt,
      source,
      rawMessage,
      provider,
      metadata,
    } = req.body;

    const shouldStoreRawMessage = String(process.env.STORE_RAW_MESSAGES).toLowerCase() === "true";

    const fingerprint = createTransactionFingerprint({
      senderName,
      amount,
      transactionId,
      receivedAt,
      provider,
    });

    let transaction = await Transaction.findOne({
      user: userId,
      $or: [
        { fingerprint },
        ...(transactionId ? [{ transactionId }] : []),
      ],
    });

    if (!transaction) {
      transaction = await Transaction.create({
        user: userId,
        senderName,
        amount,
        transactionId: transactionId || null,
        receivedAt,
        source,
        rawMessage: shouldStoreRawMessage ? rawMessage : "",
        provider,
        metadata,
        fingerprint,
      });

      const io = req.app.get("io");
      const summary = await buildSummary(userId, "daily");
      emitTransactionCreated(io, userId, normalizeTransaction(transaction), summary);

      return res.status(201).json({
        duplicate: false,
        transaction: normalizeTransaction(transaction),
      });
    }

    return res.status(200).json({
      duplicate: true,
      transaction: normalizeTransaction(transaction),
    });
  } catch (error) {
    if (error.code === 11000) {
      return res.status(200).json({
        duplicate: true,
        message: "Transaction already exists",
      });
    }
    return next(error);
  }
}

async function listTransactions(req, res, next) {
  try {
    const range = req.query.range === "monthly" ? "monthly" : "daily";
    const startDate = getRangeStart(range);

    const transactions = await Transaction.find({
      user: req.auth.sub,
      receivedAt: { $gte: startDate },
    })
      .sort({ receivedAt: -1 })
      .lean();

    res.json({
      range,
      items: transactions.map(normalizeTransaction),
    });
  } catch (error) {
    next(error);
  }
}

async function getSummary(req, res, next) {
  try {
    const range = req.query.range === "monthly" ? "monthly" : "daily";
    const summary = await buildSummary(req.auth.sub, range);
    res.json(summary);
  } catch (error) {
    next(error);
  }
}

module.exports = {
  createTransaction,
  listTransactions,
  getSummary,
};

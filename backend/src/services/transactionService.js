const Transaction = require("../models/Transaction");

function getRangeStart(range) {
  const now = new Date();
  const start = new Date(now);

  if (range === "monthly") {
    start.setDate(1);
    start.setHours(0, 0, 0, 0);
    return start;
  }

  start.setHours(0, 0, 0, 0);
  return start;
}

async function buildSummary(userId, range = "daily") {
  const startDate = getRangeStart(range);
  const transactions = await Transaction.find({
    user: userId,
    receivedAt: { $gte: startDate },
  }).lean();

  const totalAmount = transactions.reduce((sum, transaction) => sum + transaction.amount, 0);

  return {
    range,
    totalCount: transactions.length,
    totalAmount,
    startDate,
  };
}

module.exports = {
  getRangeStart,
  buildSummary,
};


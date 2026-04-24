function notFoundHandler(_req, res) {
  res.status(404).json({ message: "Route not found" });
}

function errorHandler(error, _req, res, _next) {
  const statusCode = error.statusCode || 500;
  res.status(statusCode).json({
    message: error.message || "Internal server error",
    details: error.details || undefined,
  });
}

module.exports = {
  notFoundHandler,
  errorHandler,
};


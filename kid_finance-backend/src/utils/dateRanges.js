const getStartDateByPeriod = (period) => {
  const now = new Date();
  const startDate = new Date(now);

  switch (period) {
    case 'day':
      startDate.setHours(0, 0, 0, 0);
      break;

    case 'month':
      startDate.setMonth(now.getMonth() - 1);
      break;

    case 'halfyear':
      startDate.setMonth(now.getMonth() - 6);
      break;

    case 'year':
      startDate.setFullYear(now.getFullYear() - 1);
      break;

    default:
      throw new Error('Invalid period. Use day, month, halfyear or year');
  }

  return startDate;
};

export default getStartDateByPeriod;
package com.gamestore.service;

import com.gamestore.dao.ReportDao;

import java.util.List;
import java.util.Map;

public class ReportService {

    private final ReportDao reportDao;

    public ReportService() {
        this.reportDao = new ReportDao();
    }

    public double getTotalRevenue() {
        return reportDao.getTotalRevenue();
    }

    public int getTotalOrders() {
        return reportDao.getTotalOrders();
    }

    public int getTotalUsers() {
        return reportDao.getTotalUsers();
    }

    public int getTotalGames() {
        return reportDao.getTotalGames();
    }

    public Map<String, Integer> getMostDemanded(int limit) {
        return reportDao.getMostDemanded(limit);
    }

    public Map<String, Integer> getInventory() {
        return reportDao.getInventory();
    }

    public Map<String, Double> getMonthlySales() {
        return reportDao.getMonthlySales();
    }

    public List<Map<String, Object>> getSalesRows() {
        return reportDao.getSalesRows();
    }
}

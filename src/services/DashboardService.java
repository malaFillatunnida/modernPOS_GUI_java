/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package services;

import repositories.DashboardRepository;
/**
 *
 * @author ADVAN
 */


public class DashboardService {
    private DashboardRepository dashboardRepo;

    public DashboardService() {
        this.dashboardRepo = new DashboardRepository();
    }

    public int getTotalProducts() {
        return dashboardRepo.getTotalProducts();
    }

    public String getTodayIncomeFormatted() {
        double income = dashboardRepo.getTodayIncome();
        // Format sederhana ke Rupiah (Nanti di Phase optimasi kita buat Helper khusus Rupiah)
        return String.format("Rp %,.0f", income).replace(',', '.');
    }
}
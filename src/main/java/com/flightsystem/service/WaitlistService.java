package com.flightsystem.service;

import com.flightsystem.dao.WaitlistDAO;
import com.flightsystem.model.Waitlist;
import java.util.List;

public class WaitlistService {
    private WaitlistDAO waitlistDAO = new WaitlistDAO();

    public boolean addWaitlist(Waitlist waitlist) {
        return waitlistDAO.addWaitlist(waitlist);
    }

    public List<Waitlist> getWaitlistByFlightId(int flightId) {
        return waitlistDAO.getWaitlistByFlightId(flightId);
    }

    public boolean deleteWaitlist(int id) {
        return waitlistDAO.deleteWaitlist(id);
    }

    public boolean updateWaitlistSuccess(int id, int orderId) {
        return waitlistDAO.updateWaitlistSuccess(id, orderId);
    }

    public List<Waitlist> getWaitlistByIdCard(String idCard) {
        return waitlistDAO.getWaitlistByIdCard(idCard);
    }

    public List<Waitlist> getWaitlistByUserId(int userId) {
        return waitlistDAO.getWaitlistByUserId(userId);
    }

    public List<Waitlist> getPendingWaitlistByFlightId(int flightId) {
        return waitlistDAO.getPendingWaitlistByFlightId(flightId);
    }

    public boolean cancelWaitlist(int id) {
        return waitlistDAO.cancelWaitlist(id);
    }
}
package com.example.service;

import java.util.List;

import com.example.dao.ActivityDAO;
import com.example.dao.RegistrationDAO;
import com.example.dao.UserDAO;
import com.example.model.Activity;
import com.example.model.Registration;
import com.example.model.User;

/*
1️⃣ BUSINESS LOGIC FOR MEMBER
2️⃣ ORCHESTRATES DAOS
*/

public class MemberService {

    private ActivityDAO activityDAO = new ActivityDAO();
    private RegistrationDAO registrationDAO = new RegistrationDAO();
    private UserDAO userDAO = new UserDAO();

    public List<Activity> getAvailableActivities() {
        return activityDAO.getAllActivities();
    }

    public List<Registration> getUserRegistrations(int userId) {
        return registrationDAO.getByUserId(userId);
    }

    public void registerForActivity(int userId, int activityId) {
        if (isUserRegistered(userId, activityId)) {
            throw new RuntimeException("You are already registered for this activity.");
        }

        Activity act = null;
        for (Activity a : activityDAO.getAllActivities()) {
            if (a.getId() == activityId) {
                act = a;
                break;
            }
        }
        if (act != null) {
            if (getRemainingSpots(act) <= 0) {
                throw new RuntimeException("Activity is full.");
            }
        }

        registrationDAO.addRegistration(new Registration(userId, activityId));
    }

    public boolean isUserRegistered(int userId, int activityId) {
        for (Registration r : registrationDAO.getAllRegistrations()) {
            if (r.getUserId() == userId && r.getActivityId() == activityId) {
                return true;
            }
        }
        return false;
    }

    public void cancelRegistration(int userId, int activityId) {
        registrationDAO.cancel(userId, activityId);
    }

   public void changePassword(User user, String newPassword) {
       // 1. update memory password
       user.setPassword(newPassword);

       // 2. persist password
       userDAO.updatePassword(user.getId(), newPassword);

       // 3. persist first login flag (IMPORTANT FIX)
       userDAO.updateFirstLogin(user.getId(), false);

       // 4. update memory first login flag
       user.setFirstLogin(false);
    }

    public int getRemainingSpots(Activity activity) {
        int accepted = 0;
        for (Registration r : registrationDAO.getAllRegistrations()) {
            if (r.getActivityId() == activity.getId() && "ACCEPTED".equals(r.getStatus())) {
                accepted++;
            }
        }
        return activity.getCapacity() - accepted;
    }
}

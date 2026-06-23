package com.example.controller;

import java.util.List;

import com.example.model.Activity;
import com.example.model.Registration;
import com.example.model.User;
import com.example.service.AdminService;

/*
1️⃣ ADMIN CONTROLLER
2️⃣ WRAPS ADMIN SERVICE FOR THE VIEW
*/

public class AdminController {

    private AdminService adminService = new AdminService();
    private Runnable onLogout;

    public AdminController(Runnable onLogout) {
        this.onLogout = onLogout;
    }

    // --- READ ---
    public List<User> getMembers() { return adminService.getMembers(); }
    public List<Activity> getActivities() { return adminService.getActivities(); }
    public List<Registration> getRegistrations() { return adminService.getRegistrations(); }

    // --- CREATE ---
    public void addMember(User user) throws Exception {
        adminService.addMember(user);
    }
    public void addActivity(Activity activity) { adminService.addActivity(activity); }

    // --- UPDATE ---
    
    public void updateMember(User user) { adminService.updateMember(user); }
    public void updateActivity(Activity activity) { adminService.updateActivity(activity); }
    public void updateRegistrationStatus(int id, String status) { adminService.updateRegistrationStatus(id, status); }

    // --- DELETE ---
    public void deleteMember(int id) { adminService.deleteMember(id); }
    public void deleteActivity(int id) { adminService.deleteActivity(id); }
    public void deleteRegistration(int id) { adminService.deleteRegistration(id); }

    // --- MONITORING ---
    public int getTotalMembers() { return adminService.getTotalMembers(); }
    public int getTotalActivities() { return adminService.getTotalActivities(); }
    public int getPendingRegistrationsCount() { return adminService.getPendingRegistrationsCount(); }
    public int getParticipantsCount(int activityId) { return adminService.getParticipantsCount(activityId); }
    public List<Activity> getFullyBookedActivities() { return adminService.getFullyBookedActivities(); }
    public List<User> getMostActiveMembers() { return adminService.getMostActiveMembers(); }

    public void handleLogout() {
        if (onLogout != null) {
            onLogout.run();
        }
    }

    // --- EXTRA FOR CHARTS ---
    public List<Activity> getActivitiesByPopularity() {
        return adminService.getActivitiesByPopularity();
    }

    public int getRegistrationCountForActivity(int activityId) {
        return adminService.getRegistrationCountForActivity(activityId);
    }

    public long getPendingCount() {
        return adminService.getPendingCount();
    }

    public long getAcceptedCount() {
        return adminService.getAcceptedCount();
    }

    public long getRejectedCount() {
        return adminService.getRejectedCount();
    }

    public Activity getActivityById(int id) {
        for (Activity activity : getActivities()) {
            if (activity.getId() == id) {
                return activity;
            }
        }
        return null;
    }

    // --- APPROVE WITH CAPACITY ENFORCEMENT ---
public Registration getRegistrationById(int id) {
    for (Registration r : getRegistrations()) {
        if (r.getId() == id) return r;
    }
    return null;
}


public void approveRegistration(int regId) throws Exception {
    adminService.approveRegistration(regId);
}
}
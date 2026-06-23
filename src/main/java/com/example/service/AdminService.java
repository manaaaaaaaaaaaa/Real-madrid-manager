package com.example.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.example.dao.ActivityDAO;
import com.example.dao.RegistrationDAO;
import com.example.dao.UserDAO;
import com.example.model.Activity;
import com.example.model.Registration;
import com.example.model.User;

/*
1️⃣ BUSINESS LOGIC FOR ADMIN
2️⃣ ORCHESTRATES DAOS
*/

public class AdminService {

    private UserDAO userDAO = new UserDAO();
    private ActivityDAO activityDAO = new ActivityDAO();
    private RegistrationDAO registrationDAO = new RegistrationDAO();

    // --- READ ---
    public List<User> getMembers() { return userDAO.getMembers(); }
    public List<Activity> getActivities() { return activityDAO.getAllActivities(); }
    public List<Registration> getRegistrations() { return registrationDAO.getAllRegistrations(); }

    // --- CREATE ---
    public void addMember(User user) throws Exception {
        if (userDAO.findUser(user.getUsername()) != null) {
            throw new Exception("Username '" + user.getUsername() + "' already exists.");
        }
        userDAO.addMember(user);
    }
    public void addActivity(Activity activity) { activityDAO.addActivity(activity); }

    // --- UPDATE ---
    public void updateMember(User user) { userDAO.updateMember(user); }
    public void updateActivity(Activity activity) { activityDAO.updateActivity(activity); }
    public void updateRegistrationStatus(int id, String status) { registrationDAO.updateStatus(id, status); }

    // --- DELETE ---
    public void deleteMember(int id) { userDAO.deleteMember(id); }
    public void deleteActivity(int id) { activityDAO.deleteActivity(id); }
    public void deleteRegistration(int id) { registrationDAO.deleteRegistration(id); }

    // --- MONITORING ---
    public int getTotalMembers() { return userDAO.getTotalMembers(); }
    public int getTotalActivities() { return activityDAO.getTotalActivities(); }
    public int getPendingRegistrationsCount() { return registrationDAO.getPendingRegistrationsCount(); }

    public int getParticipantsCount(int activityId) {
        int count = 0;
        for (Registration r : registrationDAO.getAllRegistrations()) {
            if (r.getActivityId() == activityId && "ACCEPTED".equals(r.getStatus())) {
                count++;
            }
        }
        return count;
    }

    public List<Activity> getFullyBookedActivities() {
        List<Activity> fullyBooked = new ArrayList<>();
        for (Activity a : activityDAO.getAllActivities()) {
            if (getParticipantsCount(a.getId()) >= a.getCapacity()) {
                fullyBooked.add(a);
            }
        }
        return fullyBooked;
    }

    public List<User> getMostActiveMembers() {
        Map<Integer, Long> memberActivityCount = registrationDAO.getAllRegistrations().stream()
                .filter(r -> "ACCEPTED".equals(r.getStatus()))
                .collect(Collectors.groupingBy(Registration::getUserId, Collectors.counting()));

        return memberActivityCount.entrySet().stream()
                .sorted(Map.Entry.<Integer, Long>comparingByValue().reversed())
                .limit(5)
                .map(entry -> {
                    for (User u : userDAO.getMembers()) {
                        if (u.getId() == entry.getKey()) return u;
                    }
                    return null;
                })
                .filter(u -> u != null)
                .collect(Collectors.toList());
    }

    // --- EXTRA FOR CHARTS ---
    public List<Activity> getActivitiesByPopularity() {
        List<Activity> activities = activityDAO.getAllActivities();
        List<Registration> registrations = registrationDAO.getAllRegistrations();

        activities.sort((a, b) -> {
            long countA = registrations.stream()
                    .filter(r -> r.getActivityId() == a.getId()).count();
            long countB = registrations.stream()
                    .filter(r -> r.getActivityId() == b.getId()).count();
            return Long.compare(countB, countA);
        });

        return activities;
    }

    public int getRegistrationCountForActivity(int activityId) {
        return (int) registrationDAO.getAllRegistrations().stream()
                .filter(r -> r.getActivityId() == activityId)
                .count();
    }

    public long getPendingCount() {
        return registrationDAO.getAllRegistrations().stream()
                .filter(r -> r.getStatus().equals("PENDING")).count();
    }

    public long getAcceptedCount() {
        return registrationDAO.getAllRegistrations().stream()
                .filter(r -> r.getStatus().equals("ACCEPTED")).count();
    }

    public long getRejectedCount() {
        return registrationDAO.getAllRegistrations().stream()
                .filter(r -> r.getStatus().equals("REJECTED")).count();
    }

    // --- APPROVE WITH CAPACITY ENFORCEMENT ---
    public Registration getRegistrationById(int id) {
        for (Registration r : registrationDAO.getAllRegistrations()) {
            if (r.getId() == id) return r;
        }
        return null;
    }

    public Activity getActivityById(int id) {
        for (Activity a : activityDAO.getAllActivities()) {
            if (a.getId() == id) return a;
        }
        return null;
    }

    public void approveRegistration(int regId) throws Exception {
        Registration reg = getRegistrationById(regId);
        if (reg == null) throw new Exception("Registration not found.");

        Activity activity = getActivityById(reg.getActivityId());
        if (activity == null) throw new Exception("Activity not found.");

        int acceptedCount = getParticipantsCount(activity.getId());
        if (acceptedCount >= activity.getCapacity()) {
            throw new Exception("Activity is full. Cannot accept more registrations.");
        }

        updateRegistrationStatus(regId, "ACCEPTED");
    }
}
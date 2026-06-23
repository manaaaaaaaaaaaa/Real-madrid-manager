package com.example.controller;

import java.util.List;

import com.example.model.Activity;
import com.example.model.Registration;
import com.example.model.User;
import com.example.service.MemberService;

/*
1️⃣ MEMBER CONTROLLER
2️⃣ WRAPS MEMBER SERVICE FOR THE VIEW
*/

public class MemberController {

    private MemberService memberService = new MemberService();
    private Runnable onLogout;
    private User currentUser;

    public MemberController(User user, Runnable onLogout) {
        this.currentUser = user;
        this.onLogout = onLogout;
    }

    public User getCurrentUser() { return currentUser; }

    public List<Activity> getAvailableActivities() {
        return memberService.getAvailableActivities();
    }

    public List<Registration> getUserRegistrations() {
        return memberService.getUserRegistrations(currentUser.getId());
    }

    public void registerForActivity(int activityId) {
        memberService.registerForActivity(currentUser.getId(), activityId);
    }

    public boolean isUserRegistered(int activityId) {
        return memberService.isUserRegistered(currentUser.getId(), activityId);
    }

    public void cancelRegistration(int activityId) {
        memberService.cancelRegistration(currentUser.getId(), activityId);
    }

    public void changePassword(String newPassword) {
    memberService.changePassword(currentUser, newPassword);
    currentUser.setFirstLogin(false); // update in memory too
    }

    public int getRemainingSpots(Activity activity) {
        return memberService.getRemainingSpots(activity);
    }

    public void handleLogout() {
        if (onLogout != null) {
            onLogout.run();
        }
    }
}

package com.example.docflow.web.client.security;

import com.example.docflow.web.client.dto.CurrentUserDto;
import org.zkoss.zk.ui.Session;
import org.zkoss.zk.ui.Sessions;

public final class SessionHelper {

    private static final String USER_KEY = "docflow.currentUser";
    private static final String AUTH_KEY = "docflow.authHeader";

    private SessionHelper() {
    }

    public static void setCurrentUser(CurrentUserDto user, String authHeader) {
        Session session = Sessions.getCurrent();
        session.setAttribute(USER_KEY, user);
        session.setAttribute(AUTH_KEY, authHeader);
    }

    public static CurrentUserDto getCurrentUser() {
        Session session = Sessions.getCurrent(false);
        if (session == null) {
            return null;
        }
        return (CurrentUserDto) session.getAttribute(USER_KEY);
    }

    public static String getAuthHeader() {
        Session session = Sessions.getCurrent(false);
        if (session == null) {
            return null;
        }
        return (String) session.getAttribute(AUTH_KEY);
    }

    public static void clear() {
        Session session = Sessions.getCurrent(false);
        if (session != null) {
            session.removeAttribute(USER_KEY);
            session.removeAttribute(AUTH_KEY);
        }
    }
}

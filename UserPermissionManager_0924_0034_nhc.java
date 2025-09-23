// 代码生成时间: 2025-09-24 00:34:33
import io.javalin.Javalin;
import io.javalin.apibuilder.ApiBuilder.*;
import io.javalin.core.util.Header;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class UserPermissionManager {

    private static final Map<String, Map<String, Boolean>> userPermissions = new ConcurrentHashMap<>();
    // This could be replaced with a database in a real-world scenario.

    public static void main(String[] args) {
        Javalin app = Javalin.create().start(7000);
        app.routes(() -> {
            // Endpoint to add a new user with their permissions.
            post("/addUser", UserPermissionManager::addUser);

            // Endpoint to check if a user has a specific permission.
            get("/checkPermission", UserPermissionManager::checkPermission);

            // Endpoint to update a user's permission.
            patch("/updatePermission", UserPermissionManager::updatePermission);

            // Endpoint to delete a user and their permissions.
            delete("/deleteUser", UserPermissionManager::deleteUser);
        });
    }

    // Adds a new user and their permissions.
    private static void addUser(Context ctx) {
        String username = ctx.bodyAsClass(User.class).getUsername();
        Map<String, Boolean> permissions = new HashMap<>();
        ctx.bodyAsClass(User.class).getPermissions().forEach((permission, value) -> permissions.put(permission, value));

        if (userPermissions.containsKey(username)) {
            ctx.status(409).result("User already exists.");
        } else {
            userPermissions.put(username, permissions);
            ctx.status(201).result("User added successfully.");
        }
    }

    // Checks if a user has a specific permission.
    private static void checkPermission(Context ctx) {
        String username = ctx.pathParam("username");
        String permission = ctx.pathParam("permission");

        if (!userPermissions.containsKey(username)) {
            ctx.status(404).result("User not found.");
        } else if (userPermissions.get(username).getOrDefault(permission, false)) {
            ctx.result("Permission granted.");
        } else {
            ctx.result("Permission denied.");
        }
    }

    // Updates a user's permission.
    private static void updatePermission(Context ctx) {
        String username = ctx.pathParam("username");
        String permission = ctx.pathParam("permission");
        boolean value = ctx.queryParam("value").equals("true");

        if (!userPermissions.containsKey(username)) {
            ctx.status(404).result("User not found.");
        } else {
            userPermissions.get(username).put(permission, value);
            ctx.result("Permission updated.");
        }
    }

    // Deletes a user and their permissions.
    private static void deleteUser(Context ctx) {
        String username = ctx.pathParam("username");

        if (userPermissions.remove(username) != null) {
            ctx.status(200).result("User deleted successfully.");
        } else {
            ctx.status(404).result("User not found.");
        }
    }
}

/*
 * User.java
 * POJO representing a user with their permissions.
 */
class User {
    private String username;
    private Map<String, Boolean> permissions;

    public User(String username, Map<String, Boolean> permissions) {
        this.username = username;
        this.permissions = permissions;
    }

    public String getUsername() {
        return username;
    }

    public Map<String, Boolean> getPermissions() {
        return permissions;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPermissions(Map<String, Boolean> permissions) {
        this.permissions = permissions;
    }
}

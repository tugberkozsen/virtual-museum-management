package org.museum.model;

public class User {

    private int    userId;
    private String username;
    private String fullName;
    private String email;
    private String role;       // "Admin" | "Curator" | "Visitor"

    public User() {}

    public User(int userId, String username, String fullName, String email, String role) {
        this.userId   = userId;
        this.username = username;
        this.fullName = fullName;
        this.email    = email;
        this.role     = role;
    }

    public int    getUserId()   { return userId;   }
    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public String getEmail()    { return email;    }
    public String getRole()     { return role;     }

    public void setUserId(int userId)       { this.userId   = userId;   }
    public void setUsername(String u)       { this.username = u;        }
    public void setFullName(String n)       { this.fullName = n;        }
    public void setEmail(String e)          { this.email    = e;        }
    public void setRole(String r)           { this.role     = r;        }

    public boolean isAdmin()   { return "Admin".equalsIgnoreCase(role);   }
    public boolean isCurator() { return "Curator".equalsIgnoreCase(role); }
    public boolean isVisitor() { return "Visitor".equalsIgnoreCase(role); }

    @Override
    public String toString() {
        return "User{id=" + userId + ", username='" + username
                + "', role='" + role + "'}";
    }
}
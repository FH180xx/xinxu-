package com.xingxucn.client.account;

public class Account {
    private String name;
    private String uuid;
    private String token;

    public Account(String name, String uuid, String token) {
        this.name = name;
        this.uuid = uuid;
        this.token = token;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getUuid() { return uuid; }
    public String getToken() { return token; }
}

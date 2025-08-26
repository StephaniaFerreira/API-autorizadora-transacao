package com.api.transaction_authorizer;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class Response {
    public AccountStatus accountStatus;
    public List<String> violations = new ArrayList<String>();
}

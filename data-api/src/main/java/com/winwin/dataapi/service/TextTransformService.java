package com.winwin.dataapi.service;

import org.springframework.stereotype.Service;

@Service
public class TextTransformService {
    public String transform(String text) {
        return new StringBuilder(text).reverse().toString();
    }
}

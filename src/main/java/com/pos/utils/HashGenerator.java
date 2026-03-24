package com.pos.utils;

import org.mindrot.jbcrypt.BCrypt;

public class HashGenerator {
    public static void main(String[] args) {
        String adminHash = BCrypt.hashpw("admin123", BCrypt.gensalt());
        String cashierHash = BCrypt.hashpw("cashier123", BCrypt.gensalt());

        System.out.println("====== HASHES START ======");
        System.out.println("ADMIN_HASH:" + adminHash);
        System.out.println("CASHIER_HASH:" + cashierHash);
        System.out.println("====== HASHES END ======");
    }
}

package com.navat.apps.game.numberguess;

import java.util.Scanner;

class Userv1 implements User {

    static User userHandle() {    
        return new Userv1();
    }

    private Userv1() {}

    @Override
    public int guess() throws MalformedNumberException {
        return Integer.parseInt(new Scanner(System.in).nextLine().trim());
    }

    @Override
    public void display(String message) {
        System.out.println(message);            
    }


}
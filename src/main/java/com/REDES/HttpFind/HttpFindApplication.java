package com.REDES.HttpFind;

import com.REDES.HttpFind.Services.Teste;

public class HttpFindApplication {
    public static void main(String[] args) {
        Teste teste = new Teste("Hello HttpFind");
        System.out.println(teste.getAtributo());
    }
}

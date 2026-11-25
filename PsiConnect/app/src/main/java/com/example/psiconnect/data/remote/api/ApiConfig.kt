package com.example.psiconnect.data.remote.api

object ApiConfig {
    /**
     * URL base do Webservice Flask:
     * - Para emulador Android padrão, use: "/"
     * - Para testar em celular físico (via Wi-Fi), troque para o IP do seu computador na rede local:
     *   exemplo: ""
     */
    var BASE_URL: String = "http://10.0.2.2:5000/"
}

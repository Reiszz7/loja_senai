package br.com.senai.vendas.service;

import com.google.gson.Gson;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

public class ViaCepService {

    public EnderecoViaCep buscar(String cepDigitado) throws IOException {
        String cep = cepDigitado.replaceAll("\\D", "");
        if (!cep.matches("\\d{8}")) {
            throw new IllegalArgumentException("O CEP deve possuir 8 numeros.");
        }

        // Exemplo oficial: https://viacep.com.br/ws/01001000/json/
        HttpURLConnection conexao = (HttpURLConnection) URI
                .create("https://viacep.com.br/ws/" + cep + "/json/")
                .toURL()
                .openConnection();
        conexao.setRequestMethod("GET");
        conexao.setConnectTimeout(5_000);
        conexao.setReadTimeout(8_000);

        int codigoResposta = conexao.getResponseCode();
        if (codigoResposta != 200) {
            conexao.disconnect();
            throw new IOException("O ViaCEP respondeu com o codigo " + codigoResposta + ".");
        }

        String json;
        try (BufferedReader leitor = new BufferedReader(new InputStreamReader(
                conexao.getInputStream(), StandardCharsets.UTF_8))) {
            json = leitor.lines().collect(Collectors.joining());
        } finally {
            conexao.disconnect();
        }

        EnderecoViaCep endereco = new Gson().fromJson(json, EnderecoViaCep.class);
        if (endereco == null || endereco.isErro()) {
            throw new IllegalArgumentException("CEP nao encontrado.");
        }
        return endereco;
    }
}

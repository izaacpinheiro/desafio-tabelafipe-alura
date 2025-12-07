package br.com.izaacpinheiro.TabelaFIPE.service;

import java.util.List;

public interface IConverteDados {
    <T> T getData(String data, Class<T> tClass);

    <T> List<T> getList(String json, Class<T> classe);
}

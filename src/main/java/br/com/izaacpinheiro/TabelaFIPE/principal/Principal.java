package br.com.izaacpinheiro.TabelaFIPE.principal;

import br.com.izaacpinheiro.TabelaFIPE.model.ModeloRequestDTO;
import br.com.izaacpinheiro.TabelaFIPE.model.Dados;
import br.com.izaacpinheiro.TabelaFIPE.model.Veiculo;
import br.com.izaacpinheiro.TabelaFIPE.service.ApiService;
import br.com.izaacpinheiro.TabelaFIPE.service.ConverteDados;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public class Principal {

    Scanner scanner = new Scanner(System.in);

    private final String URL_BASE = "https://parallelum.com.br/fipe/api/v1/";

    private ApiService apiService = new ApiService();

    private ConverteDados conversor = new ConverteDados();

    public void showMenu() {

        var menu = """
                *** OPÇÕES ***
                Carro
                Moto
                Caminhão
                
                Digite uma das opções para consultar:
                """;

        System.out.println(menu);
        String opc = scanner.nextLine();

        String address;

        if (opc.toLowerCase().contains("carr")) {
            address = URL_BASE + "carros/marcas";
        } else if (opc.toLowerCase().contains("mot")) {
            address = URL_BASE + "motos/marcas";
        } else {
            address = URL_BASE + "caminhoes/marcas";
        }

        // o ApiService recebe a URL da requisição e retorna os dados em String
        var json = apiService.getData(address);
        //System.out.println(json);

        // converte o String json para uma lista com as marcas do veículo escolhido
        var marcas = conversor.getList(json, Dados.class);

        // organiza a lista de acordo com o código e imprime
        marcas.stream()
                .sorted(Comparator.comparing(Dados::codigo))
                .forEach(System.out::println);

        System.out.println("Informe o código da marca para consulta: ");
        var codigoMarca = scanner.nextLine();

        // pesquisa por modelo do veículo
        address = address + "/" + codigoMarca + "/modelos";
        json = apiService.getData(address);

        // usando o .getData() porque os Modelos já é uma lista
        var modeloLista = conversor.getData(json, ModeloRequestDTO.class);

        System.out.println("\nModelos dessa marca: ");
        // organiza a lista de modelos de acordo com o código e imprime
        modeloLista.modelos().stream()
                .sorted(Comparator.comparing(Dados::codigo))
                .forEach(System.out::println);

        System.out.println("Digite um trecho do nome do veículo da ser buscado: ");
        String nomeVeiculo = scanner.nextLine();

        // filtra a lista de todos os modelos por um veiculo específico e gera uma nova lista
        List<Dados> modelosFiltrados = modeloLista.modelos().stream()
                .filter(m -> m.nome().toLowerCase().contains(nomeVeiculo.toLowerCase()))
                .collect(Collectors.toList());

        System.out.println("\nModelos Filtrados");
        modelosFiltrados.forEach(System.out::println);

        System.out.println("Digite o código do modelo para busca de valores: ");
        var codigoModelo = scanner.nextLine();

        // nova requisição com o código do modelo
        address = address + "/" + codigoModelo + "/anos";
        json = apiService.getData(address);
        List<Dados> anos = conversor.getList(json, Dados.class);
        List<Veiculo> veiculos = new ArrayList<>();

        for (int i = 0; i < anos.size(); i++) {
            // nova requisição com o ano do veículo
            var enderecoAnos = address + "/" + anos.get(i).codigo();
            json = apiService.getData(enderecoAnos);
            Veiculo veiculo = conversor.getData(json, Veiculo.class);
            veiculos.add(veiculo);
        }

        System.out.println("\nTodos os veículos filtrados:");
        veiculos.forEach(System.out::println);
    }
}

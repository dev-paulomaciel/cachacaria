# Sistema de Gestão Sabor do Una — Caninha Sabor do Una (POO em Java)

Projeto prático de Programação Orientada a Objetos — **tema T15: Loja de Bebidas (cachaçaria)**.
Aplicação desktop com interface gráfica (Swing), persistência em arquivos (serialização) e arquitetura em camadas.

## Como executar

Requer **JDK 8 ou superior**.

- **Windows:** dê dois cliques em `compilar-e-executar.bat`
- **Linux/macOS:** `./compilar-e-executar.sh`
- **IDE (IntelliJ, Eclipse, NetBeans):** crie um projeto Java, use a pasta `src` como código-fonte, codificação **UTF-8**, e execute a classe `cachacaria.Main`.

No primeiro uso o sistema oferece carregar **dados de exemplo** (também em *Arquivo > Carregar dados de exemplo*).
Os dados ficam na pasta `dados/` e as faturas em `faturas/` (criadas automaticamente na pasta de onde o programa é executado).

Para alterar o nome/CNPJ da loja que aparece na tela e na fatura, edite `src/cachacaria/util/Config.java`.

## Front web (identidade Sabor do Una)

Além da interface Swing, o projeto tem um front web (HTML/CSS/JS, sem React) com a identidade visual do Sabor do Una.
O Java serve a página e uma API JSON sobre os **mesmos serviços** (`service`), então regras, estoque e arquivos são os mesmos.

- Executar: `./executar-web.sh --exemplo` (Linux/macOS) ou `executar-web.bat --exemplo` (Windows) e abrir http://localhost:8080
- `--exemplo` só é necessário na primeira vez (carrega produtos, clientes e vendas de demonstração).
- Telas: **Painel** (por mês: vendas, faturamento, lucro, **dia com mais vendas**, mais e menos vendido, melhor cliente e alertas de estoque), **Produtos** (fotos; adicionar, editar e excluir), **Clientes** (cadastrar, editar e excluir) e **Nova venda** (escolha da **data da venda**, novo cliente, fatura e alertas).
- Endpoints: `GET /api/produtos|clientes|resumo?mes=AAAA-MM`; `POST /api/venda|novo-produto|novo-cliente|excluir-produto|excluir-cliente`. Em `novo-produto` e `novo-cliente`, enviar `id` edita o registro. Toda validação (CPF, teor da cachaça, estoque, idade, data da venda não pode ser futura) é feita nos serviços Java; o JavaScript só exibe e envia os dados.
- Máscaras automáticas: CPF `123.456.789-10` e telefone `(99) 9 1234-5678` (o Java também valida e normaliza). Foto do produto: escolha o arquivo no formulário; ela é reduzida no navegador, validada no Java e gravada em `web/img/`.
- Código: `src/cachacaria/web/Servidor.java` (API) e `web/index.html` (front). Fotos e logo em `web/img/`.
- As regras continuam valendo na venda web (menor de 18 não compra cachaça, estoque insuficiente bloqueia).
- Fornecedores, compras e relatórios detalhados continuam na versão Swing.
- A versão web **não depende do Swing**: ela usa só `MainWeb`, `web/Servidor.java`, `service`, `dao`, `model` e `util`. Dá para apagar o pacote `view` e a classe `Main` e a versão web continua compilando e rodando.

## Arquitetura em camadas

```
 view      (Swing)            janelas, tabelas, formulários     -> só chama a camada service
   |
 service   (regras)           validações, estoque, faturas, relatórios
   |
 dao       (persistência)     Repositorio<T>: lê/grava arquivos .dat (serialização)
   |
 model     (entidades)        Produto, Cliente, Venda...        -> usada por todas as camadas
```

```
src/cachacaria/
├── Main.java                  ponto de entrada
├── Sistema.java               monta os repositórios e injeta nos serviços
├── model/                     Entidade, Produto, Bebida, Cachaca, Licor, Acessorio,
│                              Cliente, Fornecedor, Venda, Compra, Item, enums
├── dao/Repositorio.java       DAO genérico com serialização
├── service/                   ProdutoService, ClienteService, FornecedorService,
│                              VendaService, CompraService, RelatorioService, FaturaService
├── util/                      Validador (CPF/CNPJ), Formato (moeda/data), Config, DadosExemplo
└── view/                      MainFrame, CrudPanel<T>, FormDialog<T>, painéis e formulários
```

### Modelo de classes (herança)

```
Entidade (id, Serializable)
├── Produto (abstract: nome, custo, preço, estoque, estoqueMinimo)
│   ├── Bebida (abstract: volumeMl, teorAlcoolico)
│   │   ├── Cachaca (tipo, madeira, anosEnvelhecimento, alambique, lote)
│   │   └── Licor (sabor)
│   └── Acessorio (tipo, material)
├── Cliente (nome, cpf, telefone, email, dataNascimento)
├── Fornecedor (nome, cnpj, telefone, email, cidade)
├── Venda (data, cliente, formaPagamento, List<Item>)
└── Compra (data, fornecedor, List<Item>)
Item (produto, quantidade, preço, custo)  — linha de venda/compra
```

## O que o professor pediu e onde está

| Requisito | Onde |
|---|---|
| Entidades refletem o negócio | `Cachaca` (tipo, madeira, anos de envelhecimento, teor, lote), `Licor`, `Acessorio` |
| Registro de produtos e clientes | abas *Produtos* e *Clientes* |
| Gestão de compras e vendas | abas *Compras* e *Vendas* (`CompraService`, `VendaService`) |
| Fatura a cada venda | `FaturaService` — mostra na tela e grava `faturas/fatura_NNNNNN.txt` |
| Alerta de estoque mínimo (por produto) | `VendaService.registrar` devolve os alertas; linhas em vermelho na aba *Produtos* |
| CRUD de cada entidade | `CrudPanel<T>` (Produto, Cliente, Fornecedor); Venda e Compra: nova, consultar, listar, cancelar e alterar (pagamento / fornecedor) |
| Consultas gerenciais | aba *Relatórios* (`RelatorioService`) |
| Persistência em arquivos | `dao/Repositorio.java` (java.io + serialização) |
| Interface gráfica | pacote `view` (Java Swing) |
| Arquitetura em camadas | `view` → `service` → `dao` → `model` |

### Consultas gerenciais (aba Relatórios, por mês ou todo o período)
total de vendas, total de compras, lucro bruto, ticket médio, **produto mais vendido**, **produto menos vendido**
(inclui produtos com 0 vendas), **melhor cliente**, **dia com mais vendas**, rankings completos e produtos com estoque abaixo do mínimo.

## Regras de negócio implementadas

- **Venda de bebida alcoólica só para maiores de 18 anos** (acessórios podem ser vendidos a qualquer cliente).
- **Estoque insuficiente bloqueia a venda.** Todas as regras são validadas antes de mexer no estoque (a venda nunca fica pela metade).
- **Alerta** quando o estoque de um produto fica **abaixo** do mínimo (`estoque < estoqueMinimo`) após uma venda.
- CPF: exige 11 dígitos e não pode se repetir. A validação dos dígitos verificadores existe (`Validador.cpfValido`), mas está **desligada** para facilitar testes; para ligar, mude `VALIDAR_DIGITOS_CPF` para `true` em `util/Config.java`. O CNPJ de fornecedor continua validado.
- Cancelar venda devolve os itens ao estoque; cancelar compra retira do estoque (só se as unidades ainda existirem).
- Uma compra atualiza o preço de custo do produto para o último valor pago.

## Tópicos de pesquisa (resumo para a arguição)

**Serialização e java.io.** Serializar é converter um objeto em uma sequência de bytes para gravar em arquivo
(e depois reconstruí-lo). Basta a classe implementar `Serializable` (aqui, a superclasse `Entidade` faz isso e todas
herdam). `ObjectOutputStream.writeObject` grava e `ObjectInputStream.readObject` lê. `serialVersionUID` identifica a
versão da classe; atributos `transient` não são gravados. No `Repositorio` usamos *try-with-resources* para fechar os
streams e `BufferedInputStream/BufferedOutputStream` para melhorar o desempenho. A fatura em texto usa
`BufferedWriter` + `OutputStreamWriter` com UTF-8.

**Java Swing.** Biblioteca gráfica do Java (`javax.swing`). Usamos `JFrame` (janela), `JTabbedPane` (abas),
`JTable` + `DefaultTableModel` (tabelas), `JDialog` (formulários modais), `JComboBox`, `JSpinner`, `JOptionPane`
(mensagens) e *layout managers* (`BorderLayout`, `FlowLayout`, `GridBagLayout`). Os eventos são tratados com *listeners*
(`ActionListener`, aqui escritos como expressões lambda). A tela é criada na *Event Dispatch Thread*
(`SwingUtilities.invokeLater` em `Main`).

**Arquitetura em camadas.** Separa o programa em camadas com responsabilidades distintas, onde cada camada só
conhece a de baixo: a *view* não acessa arquivos nem tem regra de negócio; o *service* concentra as regras; o *dao*
cuida só da persistência; o *model* só representa os dados. Vantagem: dá para trocar a interface ou o armazenamento
(arquivos → banco) mexendo em uma camada só, e as regras podem ser testadas sem tela (veja `teste/TesteConsole.java`).

**CRUD.** Create, Read, Update, Delete — inserir, consultar/listar, modificar e apagar. No `Repositorio`:
`inserir`, `buscarPorId`/`listar`/`buscar`, `atualizar`, `remover`.

## Conceitos de POO usados

- **Herança:** `Entidade` → `Produto` → `Bebida` → `Cachaca`/`Licor`.
- **Classes abstratas:** `Entidade`, `Produto`, `Bebida` (não podem ser instanciadas).
- **Polimorfismo:** a tabela de produtos chama `getCategoria()` e `getDetalhes()` e cada subclasse responde do seu jeito;
  `isAlcoolico()` é sobrescrito em `Bebida`.
- **Encapsulamento:** atributos privados com getters/setters.
- **Interface e genéricos:** `Atualizavel`, `Acao<T>`, `Repositorio<T extends Entidade>`, `CrudPanel<T>`, `FormDialog<T>`.
- **Enums:** `TipoCachaca`, `FormaPagamento`.
- **Exceções:** `RegraNegocioException` (checked) para erros de regra; os formulários mostram a mensagem e mantêm os dados digitados.
- **Padrão Template Method:** `CrudPanel` e `FormDialog` definem o fluxo; cada entidade preenche os detalhes.

## Decisões de projeto (podem ser perguntadas)

- `Item` e `Venda` guardam **uma cópia** dos dados do produto/cliente no momento da operação (código, nome, preço, custo).
  Assim o histórico e as faturas não mudam se o produto for editado ou apagado depois (como uma chave estrangeira
  com "fotografia" dos dados).
- Em uma venda emitida só se altera a **forma de pagamento** (alterar itens bagunçaria estoque e fatura); para
  corrigir algo, cancela-se a venda (o estoque volta) e refaz-se.
- Os ids são gerados pelo `Repositorio` (contador gravado no arquivo junto com a lista).

## Teste das regras sem interface gráfica

```
mkdir out out_teste
javac -encoding UTF-8 -d out $(find src -name '*.java')
javac -encoding UTF-8 -cp out -d out_teste teste/TesteConsole.java
mkdir /tmp/teste && cd /tmp/teste && java -cp <caminho>/out:<caminho>/out_teste TesteConsole
```
(rode a partir de uma pasta vazia: o teste cria `dados/` e `faturas/`).

# Cenaflix Podcasts — UC10, Atividade 3

[![Verificação Java](https://github.com/leoqeiroz-cell/senac-uc10-atividade03-cenaflix/actions/workflows/verificar.yml/badge.svg)](https://github.com/leoqeiroz-cell/senac-uc10-atividade03-cenaflix/actions/workflows/verificar.yml)

Aplicação desktop para gestão de episódios de podcasts, desenvolvida com **Java Swing, JPA/Hibernate e MySQL**. O módulo reúne autenticação, permissões por perfil, cadastro, pesquisa por produtor e exclusão com confirmação.

Projeto acadêmico de **Léo Queiroz de Lima**, desenvolvido na unidade curricular **Programar aplicativos computacionais com integração de banco de dados para desktop**, do curso Técnico em Desenvolvimento de Sistemas do **SENAC**.

**[Baixar versão executável](https://github.com/leoqeiroz-cell/senac-uc10-atividade03-cenaflix/releases/latest)** · [Relatório técnico](documentacao/Relatorio_Atividade03.pdf) · [Evidências da execução](evidencias)

## Funcionalidades

- Login com identificação do nome e do perfil em uma mensagem de boas-vindas.
- Cadastro de produtor, nome e número do episódio, duração e URL do repositório; ID gerado pelo banco.
- Listagem em JTable com ordenação e pesquisa dinâmica por trecho do nome do produtor.
- Exclusão com confirmação do ID e do título e atualização automática da tabela.
- Controles habilitados conforme o perfil e autorização revalidada no serviço a cada operação.
- Validação de campos obrigatórios, limites de texto, número positivo, duração e endereços HTTP/HTTPS.
- Operações de banco em segundo plano para manter a interface responsiva.

| Perfil | Cadastrar | Listar e pesquisar | Excluir |
| --- | :---: | :---: | :---: |
| Administrador | Sim | Sim | Sim |
| Operador | Sim | Sim | Não |
| Usuário | Não | Sim | Não |

## Demonstração

![Listagem dos episódios de podcasts](evidencias/03-listagem.jpg)

![Operador com cadastro habilitado e exclusão desabilitada, mesmo com uma linha selecionada](evidencias/09-operador.jpg)

As imagens usam dados fictícios. A pasta [evidencias](evidencias) também contém o cadastro, a confirmação da exclusão pelo Administrador e a tabela após a remoção do episódio temporário. O episódio original de demonstração foi preservado.

## Tecnologias e organização

| Tecnologia | Aplicação no projeto |
| --- | --- |
| Java 17+ e Swing | Interface desktop e tarefas assíncronas com SwingWorker |
| Jakarta Persistence 3.1 e Hibernate ORM 6.6.53.Final | Mapeamento das entidades, consultas e transações |
| MySQL 8.0.16+ e Connector/J 8.4.0 | Persistência e restrições de integridade |
| Maven e Apache NetBeans 25 | Compilação, execução e documentação Javadoc |
| JUnit 5 e H2 | Testes automatizados com persistência JPA real em memória |
| GitHub Actions | Compilação, testes e Javadoc nos JDKs 17 e 21 |

O código separa entidades (`Usuario`, `Podcast`), infraestrutura (`Jpa`), autenticação e sessão (`Autenticacao`, `Sessao`), operações (`PodcastService`) e telas (`LoginFrame`, `ListaFrame`, `CadastroDialog`). Cada operação abre e fecha seu próprio EntityManager; cadastro e exclusão utilizam transações.

```text
CenaflixPodcasts/       Projeto Maven para abertura no NetBeans
  src/main/java/       Entidades, serviços e telas
  src/test/java/       Suíte JUnit
sql/                   Criação do banco e exemplo de permissões MySQL
documentacao/          Relatório e Javadoc gerada
evidencias/            Capturas e registros das verificações
executavel/            Destino do JAR baixado da release
db.properties.example  Modelo de configuração local
iniciar.bat            Inicialização no Windows
```

## Executar a versão pronta

1. Instale **Java 17 ou superior** e **MySQL 8.0.16 ou superior**.
2. Baixe e extraia o pacote ZIP da [última release](https://github.com/leoqeiroz-cell/senac-uc10-atividade03-cenaflix/releases/latest). O pacote contém o JAR com suas dependências, projeto, SQL e documentação.
3. Execute [sql/01_criar_banco.sql](sql/01_criar_banco.sql) no MySQL Workbench. O script cria `ATIVIDADE3`, as duas tabelas e as contas de demonstração; não apaga dados nem redefine senhas de contas existentes.
4. Copie `db.properties.example` para `db.properties` na raiz do pacote e informe a URL, o usuário e a senha do seu MySQL. Ajuste a porta se necessário.
5. Abra um terminal nessa pasta e execute:

```sh
java -jar executavel/cenaflix-podcasts-3.0.0.jar db.properties
```

No Windows, também é possível usar `iniciar.bat`. A aplicação requer conexão com o MySQL; ele não está embutido no JAR.

O arquivo [sql/02_permissoes_mysql_exemplo.sql](sql/02_permissoes_mysql_exemplo.sql) é opcional: substitua a senha de exemplo antes de executá-lo. A conta técnica precisa de SELECT em `usuarios` e SELECT, INSERT e DELETE em `podcasts`.

### Contas de demonstração

| Login | Senha | Perfil |
| --- | --- | --- |
| `admin` | `Cenaflix@Adm2026` | Administrador |
| `operador` | `Cenaflix@Ope2026` | Operador |
| `usuario` | `Cenaflix@Usu2026` | Usuário |

Essas credenciais são públicas, fictícias e destinadas à avaliação local. Elas pertencem ao login do Cenaflix e são diferentes da conta MySQL informada no arquivo de configuração. Não reutilize as contas de demonstração em produção.

### Campos do cadastro

Informe um número de episódio inteiro e positivo, duração entre `00:00:01` e `99:59:59` em `HH:MM:SS` e uma URL HTTP ou HTTPS sem credenciais. O ID aparece após a gravação. A validação do endereço verifica sua estrutura; não acessa nem baixa o conteúdo remoto.

## Compilar e executar pelo código-fonte

Após clonar o repositório, execute:

```sh
cd CenaflixPodcasts
mvn clean verify
```

Copie `db.properties.example` para `db.properties` **dentro de `CenaflixPodcasts`**, configure o banco e execute:

```sh
java -jar target/cenaflix-podcasts-3.0.0.jar db.properties
```

No NetBeans, use **File > Open Project** e selecione `CenaflixPodcasts`, onde está o `pom.xml`. As telas utilizam gerenciadores de layout Swing e podem ser mantidas diretamente no código, sem dependência do GUI Builder. Os fontes foram formatados pela ação **Source > Format** da IDE.

## Testes e verificações

A suíte possui **10 testes JUnit**. Por padrão, usa H2 em memória com mapeamento JPA real e não exige MySQL para rodar. O workflow executa `mvn clean verify` e gera Javadoc nos JDKs **17 e 21**, com compilação `--release 17`, `-Xlint:all` e `-Werror`.

Os cenários cobrem os três perfis, credenciais inválidas, persistência e geração de ID, filtro literal com caracteres especiais, exclusão e bloqueio de operações sem permissão, mudança de perfil, conta desativada, campos inválidos e hashes de senha.

A mesma suíte foi validada localmente com MySQL em bases exclusivas. As verificações pela interface documentam os três perfis e a exclusão efetiva de um registro temporário. Os resultados estão em [evidencias/revisao-final.txt](evidencias/revisao-final.txt).

Os testes MySQL aceitam somente bases no padrão `ATIVIDADE3_...TESTES`, pois removem episódios da base de testes entre os cenários. Use apenas uma base dedicada, preparada com uma cópia do SQL que aponte para esse nome.

## Javadoc

A [documentação gerada](documentacao/javadoc/index.html) está incluída; abra o arquivo localmente após clonar ou extrair o pacote. No NetBeans, a ação **Generate Javadoc** utiliza `nbactions.xml` e `javadoc.options`.

No terminal, dentro de `CenaflixPodcasts`, execute:

```sh
mvn compile org.codehaus.mojo:exec-maven-plugin:3.5.0:exec -Dexec.executable=javadoc "-Dexec.args=-classpath %classpath @javadoc.options"
```

O comando requer que `javadoc` esteja disponível no PATH do JDK. A saída fica em `documentacao/javadoc` e é verificada com `-Xdoclint:all` e `-Werror`.

## Cuidados implementados

As consultas JPQL usam parâmetros vinculados. Os caracteres `%`, `_` e `!` são tratados como texto na busca por produtor. As senhas são armazenadas como PBKDF2-HMAC-SHA256 com salt individual e 210.000 iterações; a configuração MySQL permanece externa ao executável e é ignorada pelo Git.

O projeto foi desenvolvido para avaliação e execução local. A adoção em produção exigiria substituir as contas conhecidas e configurar infraestrutura, conexões e operação apropriadas ao ambiente.

## Projetos relacionados

- [Atividade 1 — cadastro de filmes com JDBC](https://github.com/leoqeiroz-cell/senac-uc10-atividade01-cenaflix)
- [Atividade 2 — CRUD de filmes e filtros](https://github.com/leoqeiroz-cell/senac-uc10-atividade02-cenaflix)

As apostilas, os enunciados e o wireframe original do curso não são redistribuídos neste repositório. As evidências registram a aplicação desenvolvida.

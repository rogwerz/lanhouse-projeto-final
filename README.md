# Lan House: Projeto Final de POO

Sistema de console para gerenciar uma Lan House (clientes, créditos em minutos, sessões nos computadores,
manutenção e histórico), com persistência em banco de dados **MySQL** via **JDBC**.

## Como executar

### 1. Pré-requisitos
- JDK 21 ou superior (desenvolvido com o JDK 25)
- MySQL Server 8.x
- IntelliJ IDEA (ou outra IDE Java)

O driver JDBC do MySQL já está incluído em `lib/mysql-connector-j-9.1.0.jar`.

### 2. Criar o banco
Execute o script `banco.sql` **uma vez**, conectado como `root`. Pode ser no MySQL Workbench
(abrir o arquivo e executar) ou no terminal:

```
mysql -u root -p < banco.sql
```

O script cria o banco `lanhouse`, as tabelas, os 4 computadores e o usuário do MySQL
`lanhouse` / `lanhouse123`, que é o usuário usado pelo programa (ver `ConnectionFactory`).

> Atenção: rodar o `banco.sql` de novo apaga todos os dados e recria o banco vazio.

### 3. Rodar o programa
1. Abra esta pasta no IntelliJ.
2. Confira se o `.jar` da pasta `lib` está nas dependências do módulo
   (File → Project Structure → Modules → Dependencies). No IntelliJ ele já vem configurado.
3. Execute a classe `lanHouse.main.Main`.

Senha de administrador (opção 7, manutenção): `AdmAltera007`.

## Menu
| Opção | Ação |
|---|---|
| 1 | Cadastrar cliente |
| 2 | Recarregar créditos (minutos) |
| 3 | Status das estações e clientes |
| 4 | Iniciar sessão (PC gamer consome 1,5x) |
| 5 | Finalizar sessão |
| 6 | Deletar cliente |
| 7 | Manutenção de PC |
| 8 | Alterar senha |
| 9 | Histórico de sessões |
| 0 | Sair (encerra e cobra as sessões abertas) |

O arquivo `consultas.sql` tem consultas (somente leitura) para ver os dados gravados.

## Organização do código (`src/lanHouse`)
| Pacote | Conteúdo |
|---|---|
| `modelo` | Entidades: `Usuario`, `Computador` (abstrata), `ComputadorComum`, `ComputadorGamer`, `Sessao`, `StatusComputador`, `ComputadorFactory` |
| `conexao` | `ConnectionFactory`: cria as conexões com o MySQL |
| `dao` | `GenericDAO<T, K>`, `UsuarioDAO`, `ComputadorDAO`, `SessaoDAO` |
| `dto` | Records: `UsuarioDTO`, `ComputadorDTO`, `SessaoDTO`, `SessaoAbertaDTO` |
| `fachada` | `LanHouseFacade`: regras de negócio e conversão entidade → DTO |
| `comando` | `Comando`: interface das opções do menu |
| `main` | `Main` (início e temporizador) e `MenuConsole` (menu) |
| `excessoes` | `LanHouseException` |

## Conteúdos aplicados
- **Persistência:** MySQL com JDBC (`PreparedStatement`, `ResultSet`, try-with-resources)
- **Mapeamento objeto-relacional:** herança em tabela única (coluna `tipo`) e associações 1:N com chaves estrangeiras
- **Padrões de persistência:** DAO (`GenericDAO<T, K>`) e DTO (records)
- **Pattern criacional:** Factory (`ConnectionFactory`, `ComputadorFactory`)
- **Pattern estrutural:** Facade (`LanHouseFacade`)
- **Pattern comportamental:** Command (`Comando` + `MenuConsole`)
- **Wrapper classes, generics, classes internas, lambdas e streams**

# Módulo de Notícias — Museu Treze de Maio

Aplicação desktop em **Java + JavaFX**, com **Maven** e banco **MySQL**, para cadastro e publicação de notícias.

Entidades do sistema: **Usuário**, **Categoria** e **Notícia**.

---

## Como rodar

### Pré-requisitos

- JDK 21 ou superior
- MySQL 8 rodando localmente
- Não é preciso instalar o Maven: o projeto já traz o wrapper (`mvnw`)

### 1. Criar o banco de dados

Execute o script `banco.sql` no seu MySQL. Ele cria o banco `bdaula01`, as tabelas e as categorias iniciais:

```bash
mysql -u root -p < banco.sql
```

Depois confira os dados de conexão (usuário, senha e porta) em `src/main/java/com/example/firstapp/db/Db.java`. O padrão é `root`, sem senha, em `localhost:3306`.

### 2. Rodar a aplicação

```bash
./mvnw clean javafx:run        # macOS / Linux
mvnw.cmd clean javafx:run      # Windows
```

### Login inicial

Se o banco não tiver nenhum usuário, a aplicação cria o administrador automaticamente ao abrir:

| E-mail | Senha |
|---|---|
| `admin@museu.com` | `admin123` |

As senhas são guardadas como hash BCrypt.

---

## Estrutura do projeto

```
src/main/java/com/example/firstapp/
├── HelloApplication.java   # classe principal (abre a tela de Login)
├── model/                  # classes de domínio: Usuario, Categoria, Noticia
├── controller/             # controle das telas (um controller por FXML)
├── dao/                    # acesso aos dados (JDBC): UsuarioDAO, CategoriaDAO, NoticiaDAO
├── db/                     # conexão com o MySQL (Db.java)
└── util/                   # Janela (abre telas) e Sessao (usuário logado)

src/main/resources/com/example/firstapp/view/   # telas JavaFX (.fxml)
banco.sql                                       # script do banco
```

---

## Situação em relação aos requisitos técnicos

| Requisito | Situação |
|---|---|
| Desenvolvido exclusivamente em Java | ✅ Atende |
| Interface gráfica em JavaFX | ✅ Atende (8 telas FXML) |
| Scene Builder (recomendado) | ⚠️ Os FXML parecem escritos à mão (imports com `*`, cabeçalho sem versão) |
| Maven como gerenciador de dependências | ✅ Atende |
| Pastas `model` / `controller` / `view` / `dao` | ✅ Atende |
| POO: Encapsulamento | ⚠️ Atende parcialmente (ver item 3 abaixo) |
| POO: Herança | ❌ Só existe `HelloApplication extends Application`, que o JavaFX exige |
| POO: Polimorfismo | ❌ Só existe o `toString()` sobrescrito em `Categoria` |
| POO: Classes abstratas e interfaces | ❌ Não há nenhuma |

---

## O que ainda falta implementar

### Obrigatório (para atender aos requisitos de POO)

1. **Interface para os DAOs (interface e polimorfismo)**
   Os três DAOs repetem os mesmos métodos. Criar uma interface genérica, por exemplo:
   ```java
   public interface Dao<T> {
       void inserir(T obj) throws SQLException;
       void atualizar(T obj) throws SQLException;
       void excluir(int id) throws SQLException;
       List<T> listar() throws SQLException;
   }
   ```
   E fazer `CategoriaDAO implements Dao<Categoria>`, `NoticiaDAO implements Dao<Noticia>` e assim por diante. Nos controllers, declarar `Dao<Categoria> dao = new CategoriaDAO();`.
   > `UsuarioDAO.inserir(Usuario, String senha)` recebe a senha separada. Dá para passar a senha pelo próprio objeto antes de inserir, ou manter esse método extra além do da interface.

2. **Classe abstrata base para as entidades (classe abstrata e herança)**
   `Usuario`, `Categoria` e `Noticia` repetem o atributo `id` com `getId()`/`setId()`. Criar:
   ```java
   public abstract class Entidade {
       private Integer id;
       public Integer getId() { return id; }
       public void setId(Integer id) { this.id = id; }
   }
   ```
   E fazer as três classes `extends Entidade`. Também é possível declarar um método abstrato, como `public abstract String getDescricao();`, para cada classe implementar do seu jeito (polimorfismo).

3. **Corrigir o encapsulamento em `Sessao`**
   Hoje o atributo é público: `public static Usuario usuarioLogado;`. Deixar `private` e expor métodos:
   `getUsuarioLogado()`, `setUsuarioLogado(Usuario)` e `logout()`.

### Recomendado (melhora a nota e a qualidade)

4. **Enums no lugar de texto**
   - `Perfil { ADMIN, EDITOR, LEITOR }` em `Usuario`
   - `Situacao { RASCUNHO, PUBLICADA, ARQUIVADA }` em `Noticia`
5. **Composição no model `Noticia`**
   Trocar `categoriaId`/`categoriaNome` e `autorId`/`autorNome` por referências `Categoria categoria` e `Usuario autor`.
6. **Scene Builder**
   Abrir e salvar cada `.fxml` no Scene Builder, para ficar no formato que ele gera.
7. **Testes**
   O JUnit já está no `pom.xml`, mas não existe `src/test`. Testar pelo menos as validações e os models.
8. **Nomes vindos do modelo do IntelliJ**
   Renomear `HelloApplication` (por exemplo, `MuseuApplication`) e ajustar o `mainClass` no `pom.xml`. Opcionalmente, trocar também `groupId`/`artifactId`.

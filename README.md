# ConectaVoluntário

## Sobre o projeto

O **ConectaVoluntário** é uma plataforma desenvolvida com o propósito de conectar pessoas interessadas em realizar trabalhos voluntários a instituições e organizações sociais que necessitam de apoio para desenvolver suas atividades e projetos.

A proposta busca facilitar o acesso às oportunidades de voluntariado, permitindo que instituições divulguem suas necessidades e que voluntários encontrem iniciativas compatíveis com seus interesses e disponibilidade.

O projeto está sendo desenvolvido como parte de uma atividade acadêmica interdisciplinar do curso de **Análise e Desenvolvimento de Sistemas (ADS)** da Faculdade Católica Imaculada Conceição do Recife (FICR).

## Objetivo

Desenvolver um sistema que facilite a comunicação e a colaboração entre voluntários e instituições, centralizando a divulgação de oportunidades e o gerenciamento das inscrições.

Além disso, o projeto busca incentivar a participação social e contribuir para a aproximação entre pessoas dispostas a ajudar e organizações que desenvolvem ações sociais.

## Público-alvo

A plataforma possui dois perfis principais de usuários:

- **Voluntários:** pessoas com idade mínima de 18 anos interessadas em participar de ações e projetos sociais.
- **Instituições:** organizações que desejam divulgar oportunidades de voluntariado, gerenciar inscrições e encontrar pessoas interessadas em colaborar com suas iniciativas.

## Principais funcionalidades

Entre as funcionalidades previstas para o sistema, destacam-se:

- Cadastro e autenticação de usuários.
- Gerenciamento de perfis de voluntários.
- Cadastro e gerenciamento de instituições.
- Publicação e divulgação de oportunidades de voluntariado.
- Pesquisa e filtragem de oportunidades.
- Inscrição de voluntários em oportunidades disponíveis.
- Gerenciamento das candidaturas pelas instituições.
- Registro de participações e atividades voluntárias.
- Emissão de certificados de participação.

## Tecnologias utilizadas

| Tecnologia | Aplicação |
|---|---|
| HTML | Estrutura das páginas |
| CSS | Estilização e apresentação visual |
| Bootstrap | Componentes e responsividade da interface |
| Java | Desenvolvimento do back-end |
| Spring Boot | Organização e desenvolvimento da aplicação back-end |
| MySQL | Modelagem dos dados do sistema |
| Arquivos TXT | Armazenamento efetivo dos dados da aplicação |

## Arquitetura do sistema

Inicialmente, o projeto adota uma arquitetura monolítica modular, organizando as funcionalidades em módulos distintos dentro de uma mesma aplicação.

Essa abordagem foi escolhida para facilitar o desenvolvimento, a manutenção e a organização do código, considerando o nível de experiência da equipe e a complexidade atual do projeto.

A arquitetura poderá evoluir futuramente, caso surjam necessidades técnicas que justifiquem uma separação dos módulos em serviços independentes.

## Persistência e modelagem de dados

A modelagem dos dados está sendo desenvolvida utilizando o MySQL, com o objetivo de representar as entidades, os atributos e os relacionamentos necessários para o funcionamento do sistema.

Entretanto, o MySQL será utilizado exclusivamente como ferramenta de modelagem. A persistência efetiva das informações da aplicação será realizada por meio de arquivos TXT, conforme os requisitos definidos para o projeto.

## Organização do projeto

O sistema está sendo desenvolvido de forma modular, buscando separar as responsabilidades relacionadas aos usuários, voluntários, instituições, oportunidades, candidaturas e participações.

Essa organização pretende facilitar a compreensão do código e permitir futuras melhorias e expansões.

## Situação atual

O ConectaVoluntário encontra-se em desenvolvimento. Seus requisitos, regras de negócio, modelagem de dados e decisões arquiteturais estão sendo trabalhados pela equipe, juntamente com a elaboração das interfaces e demais componentes necessários para o funcionamento da plataforma.

## Equipe de desenvolvimento

Projeto acadêmico desenvolvido por estudantes do curso de Análise e Desenvolvimento de Sistemas (ADS) da FICR.

- Ana Vitória
- Henrique Assunção
- Miguel Rodrigues
- Matheus Felipe

---

**ConectaVoluntário — Conectando pessoas, instituições e oportunidades de transformação social.**

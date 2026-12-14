> Read in [English](README.md)

# This Isn't Even My Final Form

Mod client-side para Fabric (Minecraft 26.1.2) que liga e desliga layers do **Customizable Player Models (CPM)** automaticamente de acordo com os itens do seu inventário.

Fiz esse mod para não precisar ficar abrindo a roda de gestos do CPM toda vez que eu sacasse uma arma ou carregasse algum item específico durante roleplay.

## Prints

Modelo padrão sem nenhum item nos slots configurados:

![Modelo Padrão](.github/assets/Image1.png)

Configurando uma regra para monitorar o slot `17` ou `H1` e ativar a layer `Poção` ao detectar `minecraft:potion`:

![Configuração na GUI](.github/assets/Image2.png)

Colocando a poção no slot `17`:

![Slot do Inventário](.github/assets/Image3.png)

A layer ativa automaticamente dentro do jogo:

![Layer Ativa no CPM](.github/assets/Image4.png)

## Como funciona

O mod verifica seu inventário a cada client tick e atualiza as layers do CPM em tempo real. Toda a configuração é feita dentro do jogo pela tela do mod (acessível por tecla de atalho ou pelo Mod Menu), e as regras ficam salvas em `config/flab_rules.json`.

O que dá para configurar em cada regra:
- Monitorar a mão principal, offhand, slots de armadura, hotbar (`H1` até `H9`) ou slots internos do inventário (`9` até `35`), exigindo todos os slots marcados (`E`) ou apenas um deles (`OU`).
- Restringir a regra para ativar só quando você estiver segurando o item ou só quando *não* estiver segurando (útil para deixar uma arma nas costas até você selecionar o slot dela na hotbar).
- Ligar ou desligar uma ou várias layers do CPM ao mesmo tempo quando a regra bater.
- Definir uma prioridade (`P:`) em cada regra para que slots mais importantes vençam caso duas regras tentem mexer na mesma layer.
- Filtrar itens por ID, Nome Customizado, Lore, Item Model, Custom Model Data ou NBT (`Custom Data`) usando Exato, Contém, Regex, Regex ignorando maiúsculas/minúsculas ou inversão com `!`. Também dá para clicar em **Capturar** para puxar os triggers direto de um item que já esteja no slot selecionado.

## Requisitos

- Minecraft 26.1.2
- Fabric Loader (`>=0.20.1`) e Fabric API
- Java 25+
- [Customizable Player Models (CPM)](https://modrinth.com/mod/custom-player-models)

## Licença

CC0-1.0
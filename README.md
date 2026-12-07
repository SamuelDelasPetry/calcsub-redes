# Calculadora de sub-redes IPv4

Aplicação em Java que recebe um endereço IPv4 e a máscara de rede e mostra as informações da rede à qual o endereço pertence. Os cálculos são feitos na própria aplicação.

## Entrada

A aplicação recebe dois argumentos:

1. O endereço IPv4 em notação decimal pontuada. ex.: `172.16.45.200`
2. A máscara de rede, em prefixo (ex: `/20`) ou em notação decimal pontuada (ex: `255.255.240.0`)

## Saída

- Endereço IP em binário
- Máscara em prefixo, em decimal e em binário
- Endereço da rede
- Endereço de broadcast
- Quantidade de hosts
- Faixa de endereços que podem ser utilizados por hosts

## Como executar

É necessário ter o [Docker](https://www.docker.com/) instalado. A imagem está disponível no Docker Hub, com acesso público:

```
docker run --rm samuelpetry/calcsub-redes <ip> <mascara>
```

Exemplo com a máscara em prefixo:

```
docker run --rm samuelpetry/calcsub-redes 172.16.45.200 /20
```

Exemplo com a máscara em decimal:

```
docker run --rm samuelpetry/calcsub-redes 172.16.45.200 255.255.240.0
```

Saída dos dois exemplos:

```
Endereço IP (binário)    :  10101100.00010000.00101101.11001000
Máscara (prefixo)        :  /20
Máscara (decimal)        :  255.255.240.0
Máscara (binário)        :  11111111.11111111.11110000.00000000
Endereço da rede         :  172.16.32.0
Endereço de broadcast    :  172.16.47.255
Quantidade de hosts      :  4094
Faixa de hosts           :  172.16.32.1 a 172.16.47.254
```

## Entradas inválidas

Entradas inválidas são recusadas com uma mensagem de erro. Exemplos:

```
docker run --rm samuelpetry/calcsub-redes 300.10.0.1 /24
Endereço IP inválido

docker run --rm samuelpetry/calcsub-redes 192.168.1.10 255.0.255.0
Máscara inválida
```

São recusados: endereço fora do formato ou com octeto fora de 0 a 255, prefixo fora de 0 a 32 e máscara com bits 1 não contíguos.

## Estrutura do projeto

```
.
├── Dockerfile
├── README.md
└── src
    └── Main.java
```
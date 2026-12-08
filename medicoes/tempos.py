import sys


def ler(ficheiro, evento):
    dados = open(ficheiro, "rb").read()
    if dados[:2] in (b"\xff\xfe", b"\xfe\xff"):
        texto = dados.decode("utf-16")
    else:
        texto = dados.decode("utf-8-sig", errors="replace")
    tempos = {}
    for linha in texto.splitlines():
        if "RegistoSync" not in linha or f"evento={evento} " not in linha:
            continue
        campos = dict(p.split("=", 1) for p in linha.split() if "=" in p)
        tempos.setdefault(campos["sitio"], int(campos["t"]))
    return tempos


if len(sys.argv) != 5:
    print("Uso: py tempos.py <registo de quem envia> <diferença dele> <registo de quem recebe> <diferença dele>")
    sys.exit(1)

envio, dif_envio, rececao, dif_rececao = sys.argv[1], int(sys.argv[2]), sys.argv[3], int(sys.argv[4])
enviados = ler(envio, "ENVIO")
recebidos = ler(rececao, "RECECAO")
for sitio, t in enviados.items():
    if sitio in recebidos:
        print(sitio, (recebidos[sitio] - dif_rececao) - (t - dif_envio), "ms")
    else:
        print(sitio, "não chegou")

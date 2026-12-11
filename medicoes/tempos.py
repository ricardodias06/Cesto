import statistics
import sys


def ler(ficheiro, evento):
    dados = open(ficheiro, "rb").read()
    if dados[:2] in (b"\xff\xfe", b"\xfe\xff"):
        texto = dados.decode("utf-16")
    else:
        texto = dados.decode("utf-8-sig", errors="replace")
    eventos = []
    for linha in texto.splitlines():
        if "RegistoSync" not in linha or f"evento={evento} " not in linha:
            continue
        campos = dict(p.split("=", 1) for p in linha.split() if "=" in p)
        eventos.append((campos["sitio"], int(campos["t"])))
    return eventos


if len(sys.argv) not in (5, 6):
    print("Uso: py tempos.py <registo de quem envia> <diferença dele> <registo de quem recebe> <diferença dele> [desde]")
    print("desde (opcional): hora do PC em ms a partir da qual se conta o tempo, por exemplo quando a app reabriu.")
    sys.exit(1)

envio, dif_envio, rececao, dif_rececao = sys.argv[1], int(sys.argv[2]), sys.argv[3], int(sys.argv[4])
desde = int(sys.argv[5]) if len(sys.argv) == 6 else None

enviados = ler(envio, "ENVIO")
recebidos = [(sitio, t - dif_rececao) for sitio, t in ler(rececao, "RECECAO")]
usados = set()
tempos = []

for sitio, t in enviados:
    t_envio = t - dif_envio
    chegada = None
    for i, (s, t_rececao) in enumerate(recebidos):
        if i not in usados and s == sitio and t_rececao >= t_envio:
            chegada = i
            break
    if chegada is None:
        print(sitio, "não chegou")
        continue
    usados.add(chegada)
    t_rececao = recebidos[chegada][1]
    inicio = max(t_envio, desde) if desde is not None and desde <= t_rececao else t_envio
    tempo = t_rececao - inicio
    tempos.append(tempo)
    print(sitio, tempo, "ms")

if tempos:
    print(f"chegaram {len(tempos)} de {len(enviados)}; média {round(statistics.mean(tempos))} ms, "
          f"mediana {round(statistics.median(tempos))} ms, pior caso {max(tempos)} ms")

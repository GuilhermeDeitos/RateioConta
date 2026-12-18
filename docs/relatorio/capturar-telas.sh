#!/usr/bin/env bash
# Captura as 4 telas do app no emulador e monta uma figura lado a lado para o relatório.
# Uso: docs/relatorio/capturar-telas.sh <nome> [claro|escuro] [pt-BR|en-US]
#   ex.: docs/relatorio/capturar-telas.sh v2-claro claro pt-BR
# Gera docs/relatorio/telas/<nome>.png. Instale antes o APK da versão desejada.
set -euo pipefail
export MSYS_NO_PATHCONV=1 # Git Bash no Windows: não converter /sdcard em caminho local

NOME=${1:?informe o nome da figura}
TEMA=${2:-claro}
IDIOMA=${3:-pt-BR}
PKG=com.example.rateioconta
DIR="$(cd "$(dirname "$0")" && (pwd -W 2>/dev/null || pwd))/telas" # pwd -W: caminho que o Python do Windows entende
TMP="$DIR/.tmp-$NOME"
mkdir -p "$DIR" "$TMP"

xml() { adb shell uiautomator dump /sdcard/u.xml >/dev/null; adb shell cat /sdcard/u.xml; }
toque() { # toca no centro do componente com o id informado
  local b; b=$(xml | grep -o "id/$1\"[^>]*bounds=\"[^\"]*\"" | grep -o 'bounds="[^"]*"' | grep -o '[0-9]\+' | tr '\n' ' ')
  [ -n "$b" ] || { echo "componente $1 não encontrado" >&2; exit 1; }
  set -- $b; adb shell input tap $(( ($1+$3)/2 )) $(( ($2+$4)/2 )); sleep 1.5
}
print() { adb exec-out screencap -p > "$TMP/$1.png"; }

[ "$TEMA" = escuro ] && adb shell cmd uimode night yes >/dev/null || adb shell cmd uimode night no >/dev/null
adb shell cmd locale set-app-locales $PKG --locales "$IDIOMA"
adb shell am start -S -n $PKG/.MainActivity >/dev/null
# espera o menu aparecer (troca de tema reinicia o app e mostra a tela de abertura)
for _ in $(seq 15); do xml | grep -q "id/btnCadastroPessoas" && break; sleep 1; done; sleep 1

print 1
toque btnCadastroPessoas; print 2; adb shell input keyevent 4; sleep 1.2
toque btnLancarDespesas;  print 3; adb shell input keyevent 4; sleep 1.2
toque btnRatearConta;     print 4; adb shell input keyevent 4

# volta o emulador ao normal
adb shell cmd uimode night no >/dev/null
adb shell cmd locale set-app-locales $PKG --locales ""

python -I - "$TMP" "$DIR/$NOME.png" <<'EOF'
import sys
from PIL import Image
tmp, saida = sys.argv[1:3]
telas = [Image.open(f"{tmp}/{i}.png").convert("RGB") for i in range(1, 5)]
w, h, gap, borda = *telas[0].size, 40, 4
fig = Image.new("RGB", (4 * w + 3 * gap, h), "white")
for i, t in enumerate(telas):
    moldura = Image.new("RGB", (w, h), (60, 60, 60))  # contorno fino, como nas figuras do relato anterior
    moldura.paste(t.resize((w - 2 * borda, h - 2 * borda)), (borda, borda))
    fig.paste(moldura, (i * (w + gap), 0))
fig.thumbnail((2400, 2400))
fig.save(saida, optimize=True)
EOF
rm -rf "$TMP"
echo "figura salva em $DIR/$NOME.png"

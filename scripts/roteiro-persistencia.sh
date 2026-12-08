#!/usr/bin/env bash
# Roteiro de persistencia do Sistema Hospitalar (perfil mysql).
# Uso:
#   1) subir o back com o perfil mysql
#   2) ./scripts/roteiro-persistencia.sh criar      -> cadastra os dados
#   3) parar e subir o back de novo
#   4) ./scripts/roteiro-persistencia.sh conferir   -> confirma que os dados continuam
# Opcional: API=http://localhost:8080 ./scripts/roteiro-persistencia.sh criar

API="${API:-http://localhost:8080}"
ARQ="$(dirname "$0")/.roteiro-ids"

# data daqui a 7 dias e o dia da semana em ingles (funciona no Linux e no Mac)
if date -d "+7 days" +%F >/dev/null 2>&1; then
    DATA=$(date -d "+7 days" +%F); NUM=$(date -d "+7 days" +%u)
else
    DATA=$(date -v+7d +%F); NUM=$(date -v+7d +%u)
fi
DIAS=(x MONDAY TUESDAY WEDNESDAY THURSDAY FRIDAY SATURDAY SUNDAY)
DIA=${DIAS[$NUM]}
HOJE=$(date +%F)

# POST que devolve o id criado; mostra o erro se nao for 201
post() {
    local resp status corpo
    resp=$(curl -s -w '\n%{http_code}' -X POST "$API$1" -H 'Content-Type: application/json' -d "$2")
    status=${resp##*$'\n'}; corpo=${resp%$'\n'*}
    if [ "$status" != "201" ]; then echo "ERRO $status em POST $1: $corpo" >&2; exit 1; fi
    echo "$corpo" | grep -o '"id":[0-9]*' | head -1 | cut -d: -f2
}

# POST que DEVE ser recusado (regra de negocio): espera 4xx
deve_recusar() {
    local status
    status=$(curl -s -o /dev/null -w '%{http_code}' -X POST "$API$2" -H 'Content-Type: application/json' -d "$3")
    case "$status" in 4*) echo "OK   regra: $1 (recusado com $status)";;
                    *) echo "FALHOU regra: $1 (veio $status, esperado 4xx)";; esac
}

criar() {
    set -e
    local S; S=$(date +%s)
    PAC=$(post /api/pacientes '{"nome":"Paciente Roteiro","telefone":"31999990000","email":"roteiro'$S'@teste.com","cpf":"'${S: -10}'1","dataNascimento":"1990-05-10","endereco":{"logradouro":"Rua A","numero":"1","bairro":"Centro","cidade":"Belo Horizonte","uf":"MG","cep":"30110000"}}')
    PAC2=$(post /api/pacientes '{"nome":"Paciente Dois","telefone":"31999990001","email":"dois'$S'@teste.com","cpf":"'${S: -10}'2","dataNascimento":"1991-06-11","endereco":{"logradouro":"Rua B","numero":"2","bairro":"Centro","cidade":"Belo Horizonte","uf":"MG","cep":"30110000"}}')
    CLI=$(post /api/profissionais '{"nome":"Dra. Clinica","telefone":"31999991111","email":"cli'$S'@teste.com","registroProfissional":"CRM-MG '${S: -6}'1","categoria":"CLINICO_GERAL"}')
    CIR=$(post /api/profissionais '{"nome":"Dr. Cirurgiao","telefone":"31999992222","email":"cir'$S'@teste.com","registroProfissional":"CRM-MG '${S: -6}'2","categoria":"CIRURGIAO","areaCirurgica":"Cirurgia geral"}')
    CLI2=$(post /api/profissionais '{"nome":"Dr. Clinico Dois","telefone":"31999993333","email":"cli2'$S'@teste.com","registroProfissional":"CRM-MG '${S: -6}'3","categoria":"CLINICO_GERAL"}')
    for P in $CLI $CLI2 $CIR; do
        post /api/profissionais/$P/disponibilidades '{"diaSemana":"'$DIA'","horaInicio":"08:00","horaFim":"18:00","duracaoConsultaMin":30}' >/dev/null
    done
    QUA=$(post /api/quartos '{"numero":"R'${S: -5}'","andar":1,"capacidadeMaxima":1,"tipo":"UTI"}')
    CON=$(post /api/consultas '{"pacienteId":'$PAC',"profissionalId":'$CLI',"modalidade":"ROTINA","data":"'$DATA'","horario":"09:00","motivo":"Roteiro de persistencia"}')
    INT=$(post /api/internacoes '{"pacienteId":'$PAC',"profissionalId":'$CLI',"quartoId":'$QUA',"dataEntrada":"'$HOJE'","dataPrevistaAlta":"'$DATA'","observacoes":"Roteiro"}')
    EME=$(post /api/emergencias '{"pacienteId":'$PAC2',"prioridade":"CRITICA","queixaPrincipal":"Roteiro"}')
    PRO=$(post /api/procedimentos '{"pacienteId":'$PAC',"cirurgiaoId":'$CIR',"dataPrevista":"'$DATA'","horarioPrevisto":"11:00","descricao":"Roteiro","tipoCirurgia":"ELETIVA","salaCirurgica":"SALA_1","observacoesPreOperatorias":"Jejum"}')
    printf 'pacientes %s\npacientes %s\nprofissionais %s\nprofissionais %s\nquartos %s\nconsultas %s\ninternacoes %s\nemergencias %s\nprocedimentos %s\n' \
        $PAC $PAC2 $CLI $CIR $QUA $CON $INT $EME $PRO > "$ARQ"
    echo "Dados criados. Ids salvos em $ARQ"

    echo "--- regras de negocio no banco ---"
    deve_recusar "profissional com dois atendimentos no mesmo horario" /api/consultas '{"pacienteId":'$PAC2',"profissionalId":'$CLI',"modalidade":"ROTINA","data":"'$DATA'","horario":"09:00","motivo":"Duplicada"}'
    deve_recusar "paciente com dois atendimentos no mesmo horario" /api/consultas '{"pacienteId":'$PAC',"profissionalId":'$CLI2',"modalidade":"ROTINA","data":"'$DATA'","horario":"09:00","motivo":"Duplicada"}'
    deve_recusar "quarto lotado" /api/internacoes '{"pacienteId":'$PAC2',"profissionalId":'$CLI',"quartoId":'$QUA',"dataEntrada":"'$HOJE'","dataPrevistaAlta":"'$DATA'","observacoes":"Lotado"}'
    deve_recusar "sala cirurgica ja reservada" /api/procedimentos '{"pacienteId":'$PAC2',"cirurgiaoId":'$CIR',"dataPrevista":"'$DATA'","horarioPrevisto":"11:00","descricao":"Mesma sala","tipoCirurgia":"ELETIVA","salaCirurgica":"SALA_1","observacoesPreOperatorias":"x"}'
    echo "Agora PARE e SUBA o back de novo e rode: $0 conferir"
}

conferir() {
    [ -f "$ARQ" ] || { echo "Rode '$0 criar' antes."; exit 1; }
    local falhas=0 recurso id status
    while read -r recurso id; do
        status=$(curl -s -o /dev/null -w '%{http_code}' "$API/api/$recurso/$id")
        if [ "$status" = "200" ]; then echo "OK     /api/$recurso/$id"; else echo "FALHOU /api/$recurso/$id ($status)"; falhas=$((falhas+1)); fi
    done < "$ARQ"
    [ "$falhas" = 0 ] && echo "Tudo persistiu apos reiniciar." || echo "$falhas registro(s) sumiram."
}

case "$1" in criar) criar;; conferir) conferir;; *) echo "Uso: $0 criar|conferir";; esac

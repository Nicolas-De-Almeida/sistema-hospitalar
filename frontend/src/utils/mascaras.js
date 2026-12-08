import { UFS } from '../services/localidades'


// Formatam o texto enquanto a pessoa escreve.

// 12345678901 -> 123.456.789-01
export function mascararCpf(valor) {
    const numeros = valor.replace(/\D/g, '').slice(0, 11)
    return numeros
        .replace(/(\d{3})(\d)/, '$1.$2')
        .replace(/(\d{3})(\d)/, '$1.$2')
        .replace(/(\d{3})(\d{1,2})$/, '$1-$2')
}

// 31999998888 -> (31) 99999-8888  |  3133334444 -> (31) 3333-4444
export function mascararTelefone(valor) {
    const n = valor.replace(/\D/g, '').slice(0, 11)

    if (n.length === 0) return ''
    if (n.length <= 2) return `(${n}`
    if (n.length <= 6) return `(${n.slice(0, 2)}) ${n.slice(2)}`
    if (n.length <= 10) return `(${n.slice(0, 2)}) ${n.slice(2, 6)}-${n.slice(6)}`
    return `(${n.slice(0, 2)}) ${n.slice(2, 7)}-${n.slice(7)}`
}

// 30130010 -> 30130-010
export function mascararCep(valor) {
    const n = valor.replace(/\D/g, '').slice(0, 8)
    return n.length > 5 ? `${n.slice(0, 5)}-${n.slice(5)}` : n
}


const SIGLA_CONSELHO = 'CRM'
const MAX_DIGITOS_REGISTRO = 7

// Escreve o registro aos poucos: CRM, depois a UF e por fim o número.
// Devolve o texto formatado (CRM-MG 12345) e, se alguma tecla foi recusada, o aviso para mostrar.

export function mascararRegistro(texto) {
    const digitado = texto.toUpperCase().replace(/[^A-Z0-9]/g, '')

    // "C", "CR" e "CRM" ainda são o começo da sigla: ficam como estão
    if (SIGLA_CONSELHO.startsWith(digitado)) return { valor: digitado, aviso: '' }

    // A sigla CRM é fixa: quem digita só o estado e o número ("MG123") também é aceito
    const resto = digitado.startsWith(SIGLA_CONSELHO) ? digitado.slice(SIGLA_CONSELHO.length) : digitado
    let aceito = SIGLA_CONSELHO
    let aviso = ''

    for (const caractere of resto) {
        aviso = avisoDoCaractere(aceito, caractere)
        if (aviso) break
        aceito += caractere
    }
    return { valor: formatarRegistro(aceito), aviso }
}

// Diz por que o caractere não pode entrar agora ('' = pode entrar)
function avisoDoCaractere(aceito, caractere) {
    const ehLetra = /[A-Z]/.test(caractere)
    const posicao = aceito.length

    if (posicao < SIGLA_CONSELHO.length) {
        return caractere === SIGLA_CONSELHO[posicao] ? '' : 'O registro começa com as letras CRM.'
    }
    if (posicao < SIGLA_CONSELHO.length + 2) {
        if (!ehLetra) return 'Digite primeiro a sigla do estado (2 letras). Os números vêm depois.'
        const uf = aceito.slice(SIGLA_CONSELHO.length) + caractere
        return UFS.some((sigla) => sigla.startsWith(uf)) ? '' : 'Sigla de estado inválida. Exemplo: MG.'
    }
    if (ehLetra) return 'Depois da sigla do estado, só são permitidos números.'

    const digitos = posicao - SIGLA_CONSELHO.length - 2
    return digitos >= MAX_DIGITOS_REGISTRO
        ? `O número do registro tem no máximo ${MAX_DIGITOS_REGISTRO} dígitos.`
        : ''
}

// CRMMG123 -> CRM-MG 123 (o hífen e o espaço entram sozinhos, aos poucos)
function formatarRegistro(aceito) {
    const conselho = aceito.slice(0, SIGLA_CONSELHO.length)
    const uf = aceito.slice(SIGLA_CONSELHO.length, SIGLA_CONSELHO.length + 2)
    const numero = aceito.slice(SIGLA_CONSELHO.length + 2)
    return conselho + (uf ? `-${uf}` : '') + (numero ? ` ${numero}` : '')
}

// "crm/mg 123" -> "CRM-MG 123". Devolve null se não tiver o formato CRM + UF + número.
export function normalizarRegistro(valor) {
    const partes = valor.trim().toUpperCase().match(/^CRM[\s/-]*([A-Z]{2})[\s/-]*(\d{1,7})$/)
    return partes ? `CRM-${partes[1]} ${partes[2]}` : null
}
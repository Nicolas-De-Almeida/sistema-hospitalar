// Avisos em Portuges

function nomeDoCampo(campo) {
    const rotulo = campo.labels?.[0] ?? campo.closest('div')?.querySelector('label')
    return rotulo ? rotulo.textContent.replace('*', '').trim() : 'este campo'
}

function mostrarLimite(campo, valor) {
    return campo.type === 'date' ? valor.split('-').reverse().join('/') : valor
}

function mensagemDoCampo(campo) {
    const nome = nomeDoCampo(campo)
    const { validity } = campo

    if (validity.valueMissing) {
        return campo.tagName === 'SELECT' ? `Selecione uma opção em "${nome}".` : `Preencha o campo "${nome}".`
    }
    if (validity.typeMismatch && campo.type === 'email') return `Informe um e-mail válido em "${nome}".`
    if (validity.rangeUnderflow) {
        return campo.type === 'date'
            ? `A data de "${nome}" não pode ser anterior a ${mostrarLimite(campo, campo.min)}.`
            : `O valor de "${nome}" não pode ser menor que ${campo.min}.`
    }
    if (validity.rangeOverflow) {
        return campo.type === 'date'
            ? `A data de "${nome}" não pode ser posterior a ${mostrarLimite(campo, campo.max)}.`
            : `O valor de "${nome}" não pode ser maior que ${campo.max}.`
    }
    if (validity.tooShort) return `"${nome}" deve ter no mínimo ${campo.minLength} caracteres.`
    if (validity.tooLong) return `"${nome}" deve ter no máximo ${campo.maxLength} caracteres.`
    if (validity.patternMismatch) return `O formato de "${nome}" é inválido.`
    return `O valor de "${nome}" é inválido.`
}

// Procura o primeiro campo inválido do formulário
export function mensagemDoPrimeiroCampoInvalido(formulario) {
    const campo = Array.from(formulario.elements).find((item) => item.willValidate && !item.validity.valid)
    if (!campo) return ''
    campo.focus()
    return mensagemDoCampo(campo)
}

// Se algum campo estiver inválido, mostra a mensagem.
export function validando(aoEnviar, setErro) {
    return (e) => {
        const mensagem = mensagemDoPrimeiroCampoInvalido(e.currentTarget)
        if (mensagem) {
            e.preventDefault()
            setErro(mensagem)
            return
        }
        return aoEnviar(e)
    }
}
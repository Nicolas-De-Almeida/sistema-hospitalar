import { useState } from 'react'
import { X, Bed } from 'lucide-react'

import { atualizarQuarto, cadastrarQuarto } from '../../services/hospitalService'
import { TIPOS_QUARTO } from '../../utils/rotulos'

// Classes repetidas em todos os campos (assim só muda o visual em um lugar)
const classeInput = 'w-full px-3 py-2 border border-slate-200 rounded-lg text-sm text-slate-800 focus:outline-none focus:border-cyan-700 transition-colors placeholder:text-slate-300'
const classeLabel = 'block text-xs font-semibold text-slate-700 mb-1'
const classeAviso = 'text-xs font-semibold text-red-600 mt-1'

const MAX_DIGITOS_NUMERO = 5
const ANDAR_MAXIMO = 99

// Estado inicial: vazio (novo quarto) ou preenchido com os dados do quarto (edição)
function formularioInicial(quarto) {
    return {
        numero: quarto?.numero ?? '',
        andar: quarto ? String(quarto.andar) : '',
        tipo: quarto?.tipo ?? '',
        capacidadeMaxima: quarto ? String(quarto.capacidadeMaxima) : '',
    }
}

const avisosVazios = { numero: '', andar: '', capacidade: '' }

// Serve para cadastrar e para editar. Devolve o quarto salvo para quem abriu o modal (onSalvo).
export default function ModalQuarto({ isOpen, onClose, onSalvo, quarto = null }) {
    const editando = quarto !== null
    const [form, setForm] = useState(() => formularioInicial(quarto))
    const [avisos, setAvisos] = useState(avisosVazios)
    const [salvando, setSalvando] = useState(false)
    const [erro, setErro] = useState('')

    if (!isOpen) return null

    // Cada tipo de quarto comporta um número máximo de pacientes
    const limite = TIPOS_QUARTO[form.tipo]?.limite

    // Os campos de número só aceitam dígitos; o que sobrar é descartado e a pessoa é avisada
    function mudarNumero(e) {
        const texto = e.target.value
        const digitos = texto.replace(/\D/g, '')
        let aviso = ''
        if (digitos !== texto) aviso = 'O número do quarto aceita apenas números.'
        else if (digitos.length > MAX_DIGITOS_NUMERO) aviso = `O número do quarto tem no máximo ${MAX_DIGITOS_NUMERO} dígitos.`

        setForm({ ...form, numero: digitos.slice(0, MAX_DIGITOS_NUMERO) })
        setAvisos({ ...avisos, numero: aviso })
    }

    function mudarAndar(e) {
        const texto = e.target.value
        const digitos = texto.replace(/\D/g, '')
        let aviso = ''
        if (digitos !== texto) aviso = 'O andar aceita apenas números.'
        else if (Number(digitos) > ANDAR_MAXIMO) aviso = `O andar vai de 0 a ${ANDAR_MAXIMO}.`

        setForm({ ...form, andar: Number(digitos) > ANDAR_MAXIMO ? form.andar : digitos })
        setAvisos({ ...avisos, andar: aviso })
    }

    function mudarCapacidade(e) {
        const texto = e.target.value
        const digitos = texto.replace(/\D/g, '').slice(0, 2)
        let aviso = ''
        let valor = digitos
        if (digitos !== texto) aviso = 'A capacidade aceita apenas números.'
        if (limite && Number(digitos) > limite) {
            valor = String(limite)
            aviso = `Esse tipo de quarto comporta no máximo ${limite} ${limite === 1 ? 'paciente' : 'pacientes'}.`
        }

        setForm({ ...form, capacidadeMaxima: valor })
        setAvisos({ ...avisos, capacidade: aviso })
    }

    // Ao trocar o tipo, a capacidade não pode passar do limite do novo tipo
    function trocarTipo(e) {
        const tipo = e.target.value
        const novoLimite = TIPOS_QUARTO[tipo]?.limite
        const capacidade = Number(form.capacidadeMaxima)
        const ajustada = novoLimite && capacidade > novoLimite ? String(novoLimite) : form.capacidadeMaxima
        setForm({ ...form, tipo, capacidadeMaxima: ajustada })
        setAvisos({ ...avisos, capacidade: '' })
    }

    // Limpa o formulário e fecha
    function fechar() {
        setForm(formularioInicial(quarto))
        setAvisos(avisosVazios)
        setErro('')
        onClose()
    }

    async function salvar(e) {
        e.preventDefault()
        setErro('')

        if (!form.numero || form.andar === '' || !form.tipo || !form.capacidadeMaxima) {
            setErro('Preencha todos os campos obrigatórios.')
            return
        }
        if (Number(form.capacidadeMaxima) < 1) {
            setErro('A capacidade deve ser de pelo menos 1 leito.')
            return
        }
        setSalvando(true)

        const dados = {
            numero: form.numero.trim(),
            andar: Number(form.andar),
            capacidadeMaxima: Number(form.capacidadeMaxima),
            tipo: form.tipo,
        }

        try {
            const salvo = editando ? await atualizarQuarto(quarto.id, dados) : await cadastrarQuarto(dados)
            if (onSalvo) await onSalvo(salvo)
            fechar()
        } catch (e) {
            // Mostra a mensagem do back end ("Já existe um quarto cadastrado com este número")
            setErro(e.message)
        } finally {
            setSalvando(false)
        }
    }

    return (
        <div className="fixed inset-0 bg-black/60 z-50 flex items-center justify-center p-4">
            <div className="bg-white rounded-2xl w-full max-w-md shadow-2xl overflow-hidden max-h-[90vh] flex flex-col">
                <div className="p-6 pb-2">
                    <div className="flex items-start justify-between mb-3">
                        <div className="bg-teal-50 text-teal-800 p-2.5 rounded-xl border border-teal-100">
                            <Bed className="w-6 h-6"/>
                        </div>
                        <button type="button" onClick={fechar} className="text-slate-400 hover:text-slate-600 p-1 rounded-lg transition-colors cursor-pointer">
                            <X className="w-5 h-5"/>
                        </button>
                    </div>
                    <h2 className="text-xl font-bold text-slate-800">{editando ? 'Editar quarto' : 'Novo quarto'}</h2>
                    <p className="text-xs text-slate-400 mt-1">
                        {editando ? 'Altere as informações do quarto.' : 'Preencha as informações para cadastrar o quarto.'}
                    </p>
                </div>

                <form onSubmit={salvar} noValidate className="p-6 pt-4 space-y-4 overflow-y-auto">
                    <div className="grid grid-cols-2 gap-3">
                        <div>
                            <label className={classeLabel}>Número <span className="text-red-500">*</span></label>
                            <input type="text" inputMode="numeric" value={form.numero} onChange={mudarNumero} placeholder="Ex.: 101" className={classeInput}/>
                            {avisos.numero && <p className={classeAviso}>{avisos.numero}</p>}
                        </div>
                        <div>
                            <label className={classeLabel}>Andar <span className="text-red-500">*</span></label>
                            <input type="text" inputMode="numeric" value={form.andar} onChange={mudarAndar} placeholder="Ex.: 1" className={classeInput}/>
                            {avisos.andar && <p className={classeAviso}>{avisos.andar}</p>}
                        </div>
                    </div>

                    <div>
                        <label className={classeLabel}>Tipo <span className="text-red-500">*</span></label>
                        <select value={form.tipo} onChange={trocarTipo} className={classeInput}>
                            <option value="">Selecione...</option>
                            {Object.entries(TIPOS_QUARTO).map(([valor, { texto }]) => (
                                <option key={valor} value={valor}>{texto}</option>
                            ))}
                        </select>
                    </div>

                    <div>
                        <label className={classeLabel}>Capacidade (leitos) <span className="text-red-500">*</span></label>
                        <input type="text" inputMode="numeric" value={form.capacidadeMaxima} onChange={mudarCapacidade} placeholder="Ex.: 2" className={classeInput}/>
                        {avisos.capacidade && <p className={classeAviso}>{avisos.capacidade}</p>}
                        <p className="text-xs text-slate-400 mt-1">
                            {limite ? `Esse tipo de quarto comporta no máximo ${limite} ${limite === 1 ? 'paciente' : 'pacientes'}.` : 'Escolha o tipo para ver o limite de leitos.'}
                        </p>
                        {editando && quarto.ocupacaoAtual > 0 && (
                            <p className="text-xs text-slate-400 mt-1">
                                Há {quarto.ocupacaoAtual} {quarto.ocupacaoAtual === 1 ? 'paciente internado' : 'pacientes internados'} agora; a capacidade não pode ser menor que isso.
                            </p>
                        )}
                    </div>

                    {erro && (
                        <div className="p-3 bg-red-50/70 border border-red-100 rounded-xl text-red-600 text-xs font-semibold">
                            {erro}
                        </div>
                    )}

                    <div className="flex items-center justify-between pt-2">
                        <button type="button" onClick={fechar} className="px-4 py-2 border border-slate-200 rounded-xl text-slate-600 hover:bg-slate-50 text-sm font-semibold transition-colors cursor-pointer">Cancelar</button>
                        <button type="submit" disabled={salvando} className="px-5 py-2 bg-cyan-800 hover:bg-cyan-900 text-white rounded-xl text-sm font-semibold transition-colors cursor-pointer shadow-sm disabled:opacity-60 disabled:cursor-not-allowed">
                            {salvando ? 'Salvando...' : 'Salvar'}
                        </button>
                    </div>
                </form>
            </div>
        </div>
    )
}
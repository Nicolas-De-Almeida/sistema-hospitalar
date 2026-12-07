import { useEffect, useState } from 'react'

import AvisoErro from '../components/AvisoErro'
import BarrasContagem from '../components/BarrasContagem'

import { useDados } from '../hooks/useDados'
import {
    indicadorAtendimentosPorModalidade,
    indicadorAtendimentosPorProfissional,
    indicadorConsultasRealizadas,
    indicadorQuartos,
} from '../services/hospitalService'

const classeData = 'px-3 py-2 border border-slate-200 rounded-lg text-sm text-slate-800 bg-white focus:outline-none focus:border-cyan-700'

// Datas no formato AA-MM-DD
function paraTexto(data) {
    const mes = String(data.getMonth() + 1).padStart(2, '0')
    const dia = String(data.getDate()).padStart(2, '0')
    return `${data.getFullYear()}-${mes}-${dia}`
}

function CartaoNumero({ titulo, valor, detalhe }) {
    return (
        <div className="bg-white border border-slate-200 rounded-2xl shadow-sm p-5">
            <p className="text-[11px] font-bold text-slate-400 uppercase tracking-wider">{titulo}</p>
            <p className="text-3xl font-bold text-slate-800 mt-2">{valor}</p>
            {detalhe && <p className="text-xs text-slate-400 mt-1">{detalhe}</p>}
        </div>
    )
}

export default function PainelIndicadores() {
    // Período padrão: do dia 1 do mês até hoje(qualquer q seja "hoje")
    const hoje = new Date()
    const [inicio, setInicio] = useState(paraTexto(new Date(hoje.getFullYear(), hoje.getMonth(), 1)))
    const [fim, setFim] = useState(paraTexto(hoje))

    const [consultas, setConsultas] = useState(null)
    const [erroConsultas, setErroConsultas] = useState('')
    const [quartos, setQuartos] = useState(null)
    const [erroQuartos, setErroQuartos] = useState('')

    const modalidades = useDados(indicadorAtendimentosPorModalidade)
    const profissionais = useDados(indicadorAtendimentosPorProfissional)

    // Refaz a contagem de consultas sempre que o período muda
    useEffect(() => {
        if (!inicio || !fim) return
        let atual = true
        setErroConsultas('')
        indicadorConsultasRealizadas(inicio, fim)
            .then((resposta) => atual && setConsultas(resposta))
            .catch((e) => {
                if (!atual) return
                setConsultas(null)
                setErroConsultas(e.message)
            })
        return () => { atual = false }
    }, [inicio, fim])

    useEffect(() => {
        indicadorQuartos().then(setQuartos).catch((e) => setErroQuartos(e.message))
    }, [])

    return (
        <div>
            <div className="mb-6">
                <span className="font-bold tracking-wider text-cyan-800 uppercase">INDICADORES</span>
            </div>

            <div className="flex flex-wrap items-end gap-4 mb-4">
                <div>
                    <label className="block text-[11px] font-bold text-slate-400 uppercase tracking-wider mb-1">De</label>
                    <input type="date" value={inicio} onChange={(e) => setInicio(e.target.value)} className={classeData}/>
                </div>
                <div>
                    <label className="block text-[11px] font-bold text-slate-400 uppercase tracking-wider mb-1">Até</label>
                    <input type="date" value={fim} onChange={(e) => setFim(e.target.value)} className={classeData}/>
                </div>
            </div>

            <AvisoErro mensagem={erroConsultas || erroQuartos}/>

            <div className="grid grid-cols-1 md:grid-cols-3 gap-4 mb-6">
                <CartaoNumero titulo="Consultas realizadas" valor={consultas?.total ?? '-'} detalhe="No período escolhido"/>
                <CartaoNumero titulo="Quartos disponíveis" valor={quartos?.disponiveis ?? '-'}
                    detalhe={quartos ? `de ${quartos.total} quartos` : ''}/>
                <CartaoNumero titulo="Quartos ocupados" valor={quartos?.ocupados ?? '-'}
                    detalhe={quartos ? `de ${quartos.total} quartos` : ''}/>
            </div>

            <div className="grid grid-cols-1 lg:grid-cols-2 gap-4">
                <BarrasContagem titulo="Atendimentos por modalidade" itens={modalidades.dados}
                    carregando={modalidades.carregando} erro={modalidades.erro}
                    vazio="Nenhum atendimento registrado."/>
                <BarrasContagem titulo="Atendimentos por profissional" itens={profissionais.dados}
                    carregando={profissionais.carregando} erro={profissionais.erro}
                    vazio="Nenhum atendimento com profissional."/>
            </div>
        </div>
    )
}
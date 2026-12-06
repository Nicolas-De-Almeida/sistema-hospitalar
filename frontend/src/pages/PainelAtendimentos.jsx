import { useCallback, useState } from 'react'

import CampoFiltro from '../components/CampoFiltro'
import LinhaEstado from '../components/LinhaEstado'

import { useDados } from '../hooks/useDados'
import { listarAtendimentos, listarPacientes, listarProfissionais } from '../services/hospitalService'
import { getIniciais } from '../utils/primeiraLetraMaiuscula'
import { formatarData, formatarHora, SITUACOES_ATENDIMENTO } from '../utils/rotulos'

export default function GestaoAtendimentos() {
    const [pacienteId, setPacienteId] = useState('')
    const [profissionalId, setProfissionalId] = useState('')
    const [situacao, setSituacao] = useState('')

    const pacientes = useDados(listarPacientes)
    const profissionais = useDados(listarProfissionais)

    // Os filtros são enviados ao back end, que devolve só os atendimentos que combinam
    const buscarAtendimentos = useCallback(
        () => listarAtendimentos({ pacienteId, profissionalId, situacao }),
        [pacienteId, profissionalId, situacao])
    const { dados: atendimentos, carregando, erro } = useDados(buscarAtendimentos)

    const opcoesPacientes = pacientes.dados.map((p) => ({ valor: p.id, texto: p.nome }))
    const opcoesProfissionais = profissionais.dados.map((p) => ({ valor: p.id, texto: p.nome }))

    return (
        <div>
            <div className="mb-6">
                <span className="font-bold tracking-wider text-cyan-800 uppercase">ATENDIMENTOS</span>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-3 gap-4 mb-4">
                <CampoFiltro rotulo="Paciente" valor={pacienteId} onChange={setPacienteId}
                    opcoes={opcoesPacientes} textoTodos="Todos os pacientes" />
                <CampoFiltro rotulo="Profissional" valor={profissionalId} onChange={setProfissionalId}
                    opcoes={opcoesProfissionais} textoTodos="Todos os profissionais" />
                <CampoFiltro rotulo="Situação" valor={situacao} onChange={setSituacao}
                    opcoes={SITUACOES_ATENDIMENTO} textoTodos="Todas as situações" />
            </div>

            <div className="bg-white border border-slate-200 rounded-2xl shadow-sm overflow-hidden">
                <div className="p-5 border-b border-slate-100">
                    <h2 className="font-bold text-slate-800 text-base">Todos os atendimentos</h2>
                    <p className="text-xs text-slate-400 mt-0.5">{atendimentos.length} atendimentos encontrados</p>
                </div>

                <div className="overflow-x-auto">
                    <table className="w-full text-left text-xs">
                        <thead>
                            <tr className="text-slate-400 font-bold border-b border-slate-100 bg-slate-50/50">
                                <th className="py-3 px-5">DATA</th>
                                <th className="py-3 px-5">HORÁRIO</th>
                                <th className="py-3 px-5">TIPO</th>
                                <th className="py-3 px-5">PACIENTE</th>
                                <th className="py-3 px-5">PROFISSIONAL</th>
                                <th className="py-3 px-5">SITUAÇÃO</th>
                            </tr>
                        </thead>
                        <tbody className="divide-y divide-slate-100">
                            <LinhaEstado
                                colunas={6}
                                carregando={carregando}
                                erro={erro}
                                quantidade={atendimentos.length}
                                vazio="Nenhum atendimento encontrado para esses filtros."/>
                            {atendimentos.map((atendimento) => (
                                <tr key={atendimento.id} className="hover:bg-slate-50/60 transition-colors">
                                    <td className="py-3.5 px-5 text-slate-800 font-bold">{formatarData(atendimento.data)}</td>
                                    <td className="py-3.5 px-5 text-slate-800 font-bold">{formatarHora(atendimento.horario)}</td>
                                    <td className="py-3.5 px-5 text-slate-600">{atendimento.modalidade}</td>
                                    <td className="py-3.5 px-5">
                                        <div className="flex items-center gap-3">
                                            <div className="w-8 h-8 rounded-lg bg-teal-50 text-teal-800 font-bold text-xs flex items-center justify-center shrink-0">
                                                {getIniciais(atendimento.pacienteNome)}
                                            </div>
                                            <span className="font-bold text-slate-800 text-xs">{atendimento.pacienteNome}</span>
                                        </div>
                                    </td>
                                    <td className="py-3.5 px-5 text-slate-600">{atendimento.profissionalNome ?? '-'}</td>
                                    <td className="py-3.5 px-5">
                                        <span className="px-2.5 py-1 rounded-md text-[11px] font-semibold bg-slate-100 text-slate-600">
                                            {atendimento.situacao}
                                        </span>
                                    </td>
                                </tr>
                            ))}
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    )
}
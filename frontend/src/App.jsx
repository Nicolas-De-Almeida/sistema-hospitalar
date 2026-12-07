import PainelPrincipal from './pages/PainelPrincipal'
import PainelPacientes from './pages/PainelPacientes'
import PainelProfissionais from './pages/PainelProfissionais'
import PainelConsultas from './pages/PainelConsultas'
import PainelInternacoes from './pages/PainelInternacoes'
import PainelQuartos from './pages/PainelQuartos'
import PainelEmergencias from './pages/PainelEmergencias'
import PainelProcedimentos from './pages/PainelProcedimentos'
import Login from './pages/Login'
import RotaProtegida from './components/RotaProtegida'
import PainelAtendimentos from './pages/PainelAtendimentos'
import PainelIndicadores from './pages/PainelIndicadores'


import { BrowserRouter, Routes, Route } from 'react-router-dom'
import Layout from './components/layout'

export default function App() {
  return (

    <BrowserRouter>
      <Routes>
        {/* A tela de login fica fora do Layout (sem sidebar e topbar) */}
        <Route path="/login" element={<Login/>} />

        {/* Todo o resto só abre se tiver alguém logado */}
        <Route path="/*" element={
          <RotaProtegida>
            <Layout>
              <Routes>
                <Route path="/" element={<PainelPrincipal/>}/>
                <Route path="/pacientes" element={<PainelPacientes/>}/>
                <Route path="/profissionais" element={<PainelProfissionais/>}/>
                <Route path="/consultas" element={<PainelConsultas/>}/>
                <Route path="/internacoes" element={<PainelInternacoes/>}/>
                <Route path="/quartos" element={<PainelQuartos/>}/>
                <Route path="/emergencias" element={<PainelEmergencias/>}/>
                <Route path="/procedimentos" element={<PainelProcedimentos/>}/>
                <Route path="/atendimentos" element={<PainelAtendimentos/>}/>
                <Route path="/indicadores" element={<PainelIndicadores/>}/>
              </Routes>
            </Layout>
          </RotaProtegida>
        }/>
      </Routes>
    </BrowserRouter>
  );
}

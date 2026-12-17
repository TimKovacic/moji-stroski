import { useState } from 'react'
import {
  pridobiPoraboPoKategorijah,
  pridobiPoraboPoMesecih,
  pridobiPrimerjavoMesecev,
} from '../services/api'
import StatistikaKategorije from './StatistikaKategorije' //za N7
import MesecnaStatistika from './MesecnaStatistika' //za N8
import PrimerjavaMesecev from './PrimerjavaMesecev' //za N8

const NI_STROSKOV = 'Za izbrano obdobje ni stroškov.'

// Datum v lokalnem času v obliki 'YYYY-MM-DD' (toISOString bi uporabil UTC)
function vIsoDatum(datum) {
  const leto = datum.getFullYear()
  const mesec = String(datum.getMonth() + 1).padStart(2, '0')
  const dan = String(datum.getDate()).padStart(2, '0')
  return `${leto}-${mesec}-${dan}`
}

// Privzeto obdobje: zadnjih 6 mesecev do danes
function privzetoObdobje() {
  const danes = new Date()
  const zacetek = new Date(danes.getFullYear(), danes.getMonth() - 5, 1)
  return { od: vIsoDatum(zacetek), do: vIsoDatum(danes) }
}

// Privzeta primerjava: prejšnji in tekoči mesec
function privzetaMeseca() {
  const danes = new Date()
  const prejsnji = new Date(danes.getFullYear(), danes.getMonth() - 1, 1)
  return { prvi: vIsoDatum(prejsnji).slice(0, 7), drugi: vIsoDatum(danes).slice(0, 7) }
}

function sporociloNapake(error, privzeto) {
  return error.response?.data?.detail || privzeto
}

// N6: zavihek »Statistika« z izbiro obdobja in klici API.
// Tabele s podatki (N7: po kategorijah, N8: po mesecih in primerjava) se priklopijo
// na stanja kategorije, meseci in primerjava.
function Statistika() {
  const obdobje = privzetoObdobje()
  const meseca = privzetaMeseca()

  const [datumOd, setDatumOd] = useState(obdobje.od)
  const [datumDo, setDatumDo] = useState(obdobje.do)
  const [kategorije, setKategorije] = useState(null)
  const [meseci, setMeseci] = useState(null)
  const [napakaObdobja, setNapakaObdobja] = useState('')
  const [nalaganjeObdobja, setNalaganjeObdobja] = useState(false)

  const [prviMesec, setPrviMesec] = useState(meseca.prvi)
  const [drugiMesec, setDrugiMesec] = useState(meseca.drugi)
  const [primerjava, setPrimerjava] = useState(null)
  const [napakaPrimerjave, setNapakaPrimerjave] = useState('')
  const [nalaganjePrimerjave, setNalaganjePrimerjave] = useState(false)

  async function prikaziObdobje(e) {
    e.preventDefault()
    setNapakaObdobja('')

    // AC-05: brez datumov ali z začetnim datumom za končnim ne kličemo API
    if (!datumOd || !datumDo) {
      setNapakaObdobja('Izberi začetni in končni datum.')
      return
    }
    if (datumOd > datumDo) {
      setNapakaObdobja('Začetni datum ne sme biti za končnim datumom.')
      return
    }

    setNalaganjeObdobja(true)
    try {
      const [poKategorijah, poMesecih] = await Promise.all([
        pridobiPoraboPoKategorijah(datumOd, datumDo),
        pridobiPoraboPoMesecih(datumOd, datumDo),
      ])
      setKategorije(poKategorijah)
      setMeseci(poMesecih)
    } catch (error) {
      setKategorije(null)
      setMeseci(null)
      setNapakaObdobja(sporociloNapake(error, 'Statistike ni bilo mogoče naložiti.'))
    } finally {
      setNalaganjeObdobja(false)
    }
  }

  async function prikaziPrimerjavo(e) {
    e.preventDefault()
    setNapakaPrimerjave('')

    if (!prviMesec || !drugiMesec) {
      setNapakaPrimerjave('Izberi oba meseca.')
      return
    }

    setNalaganjePrimerjave(true)
    try {
      setPrimerjava(await pridobiPrimerjavoMesecev(prviMesec, drugiMesec))
    } catch (error) {
      setPrimerjava(null)
      setNapakaPrimerjave(sporociloNapake(error, 'Primerjave ni bilo mogoče naložiti.'))
    } finally {
      setNalaganjePrimerjave(false)
    }
  }

  return (
    <section className="partnerstva-stran statistika-stran">
      <header className="partnerstva-glava">
        <p className="nadnaslov">STATISTIKA</p>
        <h2>Statistika porabe</h2>
        <p>Izberi obdobje in preglej porabo po kategorijah in mesecih ali primerjaj dva meseca.</p>
      </header>

      <section className="panel">
        <div className="panel-glava">
          <div>
            <h3>Obdobje</h3>
            <p>Poraba po kategorijah in po mesecih.</p>
          </div>
        </div>

        <form className="analiza-obrazec statistika-obrazec" onSubmit={prikaziObdobje} noValidate>
          <div className="analiza-polje">
            <label htmlFor="statistikaOd">Začetni datum</label>
            <input id="statistikaOd" type="date" value={datumOd}
                   onChange={(e) => setDatumOd(e.target.value)} />
          </div>
          <div className="analiza-polje">
            <label htmlFor="statistikaDo">Končni datum</label>
            <input id="statistikaDo" type="date" value={datumDo}
                   onChange={(e) => setDatumDo(e.target.value)} />
          </div>
          <button className="gumb-glavni" type="submit" disabled={nalaganjeObdobja}>
            {nalaganjeObdobja ? 'Nalagam...' : 'Prikaži statistiko'}
          </button>
        </form>

        {napakaObdobja && <p className="partnerstva-sporocilo napaka">{napakaObdobja}</p>}

        {kategorije && (
          <div className="analiza-rezultat" data-testid="statistika-obdobje">
            {kategorije.length === 0 ? (
              <p>{NI_STROSKOV}</p>
            ) : (
              // N7: tabela porabe po kategorijah
              // N8: tabela porabe po mesecih
              <>
                <StatistikaKategorije kategorije={kategorije} />
                <MesecnaStatistika meseci={meseci ?? []} />
              </>
            )}
          </div>
        )}
      </section>

      <section className="panel analiza-panel">
        <div className="panel-glava">
          <div>
            <h3>Primerjava dveh mesecev</h3>
            <p>Poraba po kategorijah v dveh izbranih mesecih.</p>
          </div>
        </div>

        <form className="analiza-obrazec statistika-obrazec" onSubmit={prikaziPrimerjavo} noValidate>
          <div className="analiza-polje">
            <label htmlFor="prviMesec">Prvi mesec</label>
            <input id="prviMesec" type="month" value={prviMesec}
                   onChange={(e) => setPrviMesec(e.target.value)} />
          </div>
          <div className="analiza-polje">
            <label htmlFor="drugiMesec">Drugi mesec</label>
            <input id="drugiMesec" type="month" value={drugiMesec}
                   onChange={(e) => setDrugiMesec(e.target.value)} />
          </div>
          <button className="gumb-glavni" type="submit" disabled={nalaganjePrimerjave}>
            {nalaganjePrimerjave ? 'Nalagam...' : 'Primerjaj'}
          </button>
        </form>

        {napakaPrimerjave && <p className="partnerstva-sporocilo napaka">{napakaPrimerjave}</p>}

        {primerjava && (
          <div className="analiza-rezultat" data-testid="statistika-primerjava">
            {primerjava.length === 0 ? (
              <p>{NI_STROSKOV}</p>
            ) : (
              // N8: primerjava porabe po kategorijah med dvema mesecema
              <PrimerjavaMesecev primerjava={primerjava} />
            )}
          </div>
        )}
      </section>
    </section>
  )
}

export default Statistika

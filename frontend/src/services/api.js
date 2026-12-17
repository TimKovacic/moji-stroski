import axios from 'axios';

// Povezava za stroške
const api = axios.create({
    baseURL: 'http://localhost:8080/api/stroski', //sem React posilja zahteve, to je naslov backenda
    withCredentials: true
});

// Povezava za proračune
export const proracunApi = axios.create({
    baseURL: 'http://localhost:8080/api/proracuni',
    withCredentials: true
});

// Povezava za prijavo, registracijo in odjavo
export const prijavaApi = axios.create({
    baseURL: 'http://localhost:8080/api',
    withCredentials: true
});

// Povezave med uporabniki in finančnimi svetovalci
export const partnerstvoApi = axios.create({
    baseURL: 'http://localhost:8080/api/partnerstva',
    withCredentials: true
});

// Nasveti finančnega svetovalca (PU-08)
export const nasvetApi = axios.create({
    baseURL: 'http://localhost:8080/api/nasveti',
    withCredentials: true
});

// Statistične analize porabe (Scrum v1, N6)
export const statistikaApi = axios.create({
    baseURL: 'http://localhost:8080/api/statistika',
    withCredentials: true
});

// Poraba po kategorijah v obdobju; datuma v obliki 'YYYY-MM-DD'
export async function pridobiPoraboPoKategorijah(od, doDatuma) {
    const odgovor = await statistikaApi.get('/kategorije', { params: { od, do: doDatuma } });
    return odgovor.data;
}

// Poraba po mesecih v obdobju (tudi meseci z 0 €)
export async function pridobiPoraboPoMesecih(od, doDatuma) {
    const odgovor = await statistikaApi.get('/meseci', { params: { od, do: doDatuma } });
    return odgovor.data;
}

// Primerjava dveh mesecev po kategorijah; meseca v obliki 'YYYY-MM'
export async function pridobiPrimerjavoMesecev(prviMesec, drugiMesec) {
    const odgovor = await statistikaApi.get('/primerjava', { params: { prviMesec, drugiMesec } });
    return odgovor.data;
}

export default api;

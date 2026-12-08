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

export default api;

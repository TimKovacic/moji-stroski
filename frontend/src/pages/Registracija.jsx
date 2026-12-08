import { useState } from "react";
import { prijavaApi } from "../services/api";

function Registracija({ onPojdiNaPrijavo }) {
    const [ime, setIme] = useState("");
    const [priimek, setPriimek] = useState("");
    const [email, setEmail] = useState("");
    const [geslo, setGeslo] = useState("");
    const [vloga, setVloga] = useState("UPORABNIK");
    const [napaka, setNapaka] = useState("");
    const [uspeh, setUspeh] = useState("");

    const handleRegistracija = async (e) => {
        e.preventDefault();
        setNapaka("");
        setUspeh("");

        try {
            await prijavaApi.post("/prijava/registracija", {
                ime,
                priimek,
                email,
                geslo,
                vloga
            });

            setUspeh("Registracija je bila uspešna! Preusmerjam na prijavo ...");

            setTimeout(() => {
                onPojdiNaPrijavo();
            }, 1500);
        } catch (error) {
            setNapaka(
                error.response?.data?.detail ||
                error.response?.data?.message ||
                "Registracija ni uspela. Preveri vnesene podatke."
            );
        }
    };

    return (
        <div className="avtentikacija">
            <h1>Registracija</h1>

            <form onSubmit={handleRegistracija}>
                <div>
                    <label>Ime</label>
                    <input
                        type="text"
                        value={ime}
                        onChange={(e) => setIme(e.target.value)}
                        required
                    />
                </div>

                <div>
                    <label>Priimek</label>
                    <input
                        type="text"
                        value={priimek}
                        onChange={(e) => setPriimek(e.target.value)}
                        required
                    />
                </div>

                <div>
                    <label>E-poštni naslov</label>
                    <input
                        type="email"
                        value={email}
                        onChange={(e) => setEmail(e.target.value)}
                        required
                    />
                </div>

                <div>
                    <label>Geslo (vsaj 8 znakov)</label>
                    <input
                        type="password"
                        value={geslo}
                        onChange={(e) => setGeslo(e.target.value)}
                        minLength={8}
                        required
                    />
                </div>

                <div>
                    <label htmlFor="vloga">Vrsta računa</label>
                    <select
                        id="vloga"
                        value={vloga}
                        onChange={(e) => setVloga(e.target.value)}
                    >
                        <option value="UPORABNIK">Uporabnik</option>
                        <option value="SVETOVALEC">Finančni svetovalec</option>
                    </select>
                </div>

                {napaka && <p>{napaka}</p>}
                {uspeh && <p>{uspeh}</p>}

                {!uspeh && (
                    <button type="submit">Registriraj se</button>
                )}
            </form>

            <p className="povezava">
                Že imaš račun?
                <button type="button" onClick={onPojdiNaPrijavo}>
                    Prijavi se
                </button>
            </p>
        </div>
    );
}

export default Registracija;

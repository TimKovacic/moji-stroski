import { useState } from "react";
import { prijavaApi } from "../services/api";

function Prijava({ onPrijavaUspesna, onPojdiNaRegistracijo }) {
    const [email, setEmail] = useState("");
    const [geslo, setGeslo] = useState("");
    const [napaka, setNapaka] = useState("");

    const handlePrijava = async (e) => {
        e.preventDefault();
        setNapaka("");

        try {
            const odgovor = await prijavaApi.post("/prijava/prijava", {                email,
                geslo
            });

            onPrijavaUspesna(odgovor.data);
        } catch (error) {
            setNapaka(
                error.response?.data?.message ||
                "Prijava ni uspela. Preveri podatke."
            );
        }
    };

    return (
        <div className="avtentikacija">
            <h1>Prijava</h1>

            <form onSubmit={handlePrijava}>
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
                    <label>Geslo</label>
                    <input
                        type="password"
                        value={geslo}
                        onChange={(e) => setGeslo(e.target.value)}
                        required
                    />
                </div>

                {napaka && <p>{napaka}</p>}

                <button type="submit">Prijavi se</button>
                <p className="povezava">
                    Še nimaš računa?
                    <button type="button" onClick={onPojdiNaRegistracijo}>
                        Registriraj se
                    </button>
                </p>
            </form>
        </div>
    );
}

export default Prijava;
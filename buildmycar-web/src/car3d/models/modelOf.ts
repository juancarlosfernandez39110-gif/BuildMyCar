import type { BodyType } from '../bodies';
import { plain } from '../bodyOf';

interface CarModel {
  brand: string;
  /** Nombre del modelo, comparado tal como lo deja `plain`. */
  model: RegExp;
  /** Carrocería que representa el dibujo: con otra se ve la genérica. */
  body: BodyType;
  /** Otras versiones o generaciones con el mismo nombre. */
  except?: RegExp;
  /** Cómo se explica al usuario. */
  label: string;
}

/** Carrocerías que el usuario puede haber escrito en el modelo. */
const NOT_HATCHBACK = /\b(variant|avant|touring|sport ?tourer|sportbreak|estate|familiar|sw|cabrio\w*|sedan|limousine|coupe)\b/;
const NOT_SEDAN = /\b(avant|allroad|touring|estate|familiar|sw|cabrio\w*|coupe|compact|gran turismo|gt|all terrain)\b/;

/** Coches con dibujo propio, además de las carrocerías genéricas. */
export const MODELS = {
  AUDI_A3: {
    brand: 'audi',
    model: /^a3\b/,
    body: 'HATCHBACK',
    except: or(NOT_HATCHBACK, /\b8[lpy]\b/),
    label: 'Audi A3 Sportback de 2013 a 2020',
  },
  AUDI_A4: {
    brand: 'audi',
    model: /^a4\b/,
    body: 'SEDAN',
    except: or(NOT_SEDAN, /\bb[5-8]\b/),
    label: 'Audi A4 berlina de 2016 a 2024',
  },
  BMW_SERIE_3: {
    brand: 'bmw',
    model: /^(serie 3|3(16|18|20|25|28|30|35|40)[a-z]*)\b/,
    body: 'SEDAN',
    except: or(NOT_SEDAN, /\b(e(21|30|36|46|9[0-3])|f3[14]|g2[01])\b/),
    label: 'BMW Serie 3 berlina de 2011 a 2018',
  },
  DACIA_DUSTER: {
    brand: 'dacia',
    model: /^duster\b/,
    body: 'SUV',
    except: otherThan('duster', 2, 'ii'),
    label: 'Dacia Duster de 2018 a 2023',
  },
  FORD_FOCUS: {
    brand: 'ford',
    model: /^focus\b(?! c max)/,
    body: 'HATCHBACK',
    except: or(NOT_HATCHBACK, otherThan('focus', 3, 'iii')),
    label: 'Ford Focus de 2014 a 2018',
  },
  HYUNDAI_TUCSON: {
    brand: 'hyundai',
    model: /^tucson\b/,
    body: 'SUV',
    except: /\b(jm|lm|tl)\b/,
    label: 'Hyundai Tucson de 2020 en adelante',
  },
  KIA_SPORTAGE: {
    brand: 'kia',
    model: /^sportage\b/,
    body: 'SUV',
    except: otherThan('sportage', 5, 'v'),
    label: 'Kia Sportage de 2021 en adelante',
  },
  MERCEDES_CLASE_A: {
    brand: 'mercedes',
    model: /^(clase a|a ?\d{2,3}[a-z]*)\b/,
    body: 'HATCHBACK',
    except: or(NOT_HATCHBACK, /\bw1(68|69|76)\b/),
    label: 'Mercedes-Benz Clase A de 2018 en adelante',
  },
  MERCEDES_CLASE_C: {
    brand: 'mercedes',
    model: /^(clase c|c ?\d{2,3}[a-z]*)\b/,
    body: 'SEDAN',
    except: or(NOT_SEDAN, /\bw20[2346]\b/),
    label: 'Mercedes-Benz Clase C berlina de 2014 a 2021',
  },
  NISSAN_QASHQAI: {
    brand: 'nissan',
    model: /^qashqai\b(?! 2\b)/,
    body: 'SUV',
    except: /\b(j10|j12|e power)\b/,
    label: 'Nissan Qashqai de 2014 a 2021',
  },
  PEUGEOT_3008: {
    brand: 'peugeot',
    model: /^3008\b/,
    body: 'SUV',
    except: otherThan('3008', 2, 'ii'),
    label: 'Peugeot 3008 de 2016 a 2023',
  },
  RENAULT_CAPTUR: {
    brand: 'renault',
    model: /^captur\b/,
    body: 'SUV',
    except: otherThan('captur', 2, 'ii'),
    label: 'Renault Captur de 2019 en adelante',
  },
  RENAULT_MEGANE: {
    brand: 'renault',
    model: /^megane\b(?! e tech)/,
    body: 'HATCHBACK',
    except: or(NOT_HATCHBACK, otherThan('megane', 4, 'iv')),
    label: 'Renault Mégane de 2016 a 2023',
  },
  SEAT_ARONA: {
    brand: 'seat',
    model: /^arona\b/,
    body: 'SUV',
    label: 'SEAT Arona de 2017 en adelante',
  },
  SEAT_ATECA: {
    brand: 'seat',
    model: /^ateca\b/,
    body: 'SUV',
    label: 'SEAT Ateca de 2016 en adelante',
  },
  SEAT_IBIZA: {
    brand: 'seat',
    model: /^ibiza\b/,
    body: 'HATCHBACK',
    except: or(NOT_HATCHBACK, /\b(6[jkl]|st|sc)\b/, otherThan('ibiza', 5, 'v')),
    label: 'SEAT Ibiza de 2017 en adelante',
  },
  SEAT_LEON: {
    brand: 'seat',
    model: /^leon\b/,
    body: 'HATCHBACK',
    except: or(NOT_HATCHBACK, /\b(1[mp]|st|sc)\b/, otherThan('leon', 3, 'iii')),
    label: 'SEAT León de 2012 a 2020',
  },
  VOLKSWAGEN_GOLF: {
    brand: 'volkswagen',
    model: /^golf\b/,
    body: 'HATCHBACK',
    except: or(NOT_HATCHBACK, /\b(plus|sportsvan|alltrack)\b/, otherThan('golf', 7, 'vii')),
    label: 'Volkswagen Golf de 2012 a 2019',
  },
  VOLKSWAGEN_POLO: {
    brand: 'volkswagen',
    model: /^polo\b/,
    body: 'HATCHBACK',
    except: or(NOT_HATCHBACK, /\b(6[nrc]|9n)\b/, otherThan('polo', 6, 'vi')),
    label: 'Volkswagen Polo de 2017 en adelante',
  },
  VOLKSWAGEN_TIGUAN: {
    brand: 'volkswagen',
    model: /^tiguan\b/,
    body: 'SUV',
    except: or(/\ballspace\b/, otherThan('tiguan', 2, 'ii')),
    label: 'Volkswagen Tiguan de 2016 a 2024',
  },
  VOLKSWAGEN_T_ROC: {
    brand: 'volkswagen',
    model: /^t ?roc\b/,
    body: 'SUV',
    except: /\bcabrio\w*\b/,
    label: 'Volkswagen T-Roc de 2017 a 2025',
  },
} satisfies Record<string, CarModel>;

export type ModelId = keyof typeof MODELS;
export type DesignId = BodyType | ModelId;

/** Dibujo de un coche: el de su modelo si lo tiene; si no, el de su carrocería. */
export function designOf(car: { brand: string; model: string }, body: BodyType): DesignId {
  const [brand, name] = [plain(car.brand), plain(car.model)];
  const found = (Object.keys(MODELS) as ModelId[]).find((id) => {
    const model: CarModel = MODELS[id];
    return model.body === body && brand.split(' ')[0] === model.brand && model.model.test(name) && !model.except?.test(name);
  });
  return found ?? body;
}

function or(...patterns: RegExp[]) {
  return new RegExp(patterns.map(({ source }) => source).join('|'));
}

/** «Golf 4» o «Golf Mk4», pero no «Golf 7» ni «Golf 1.6 TDI», que habla del motor. */
function otherThan(name: string, generation: number, roman: string) {
  return new RegExp(`^${name} (?!(mk ?)?(${generation}|${roman})\\b)(mk ?)?(\\d|i{1,3}|iv|vi{0,3})(?! \\d)\\b`);
}

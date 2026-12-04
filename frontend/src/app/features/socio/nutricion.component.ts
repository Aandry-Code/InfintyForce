import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiErrorResponse } from '../../core/models/auth.model';
import { NutricionService } from '../../core/services/nutricion.service';

export type ObjetivoNutricional = 'deficit' | 'mantenimiento' | 'superavit';

export interface PlanNutricionalCalculado {
  peso: number;
  altura: number;
  bmr: number;
  caloriasMantenimiento: number;
  caloriasObjetivo: number;
  gramosProteina: number;
  caloriasProteina: number;
  factorProteina: number;
  gramosGrasas: number;
  caloriasGrasas: number;
  gramosCarbohidratos: number;
  caloriasCarbohidratos: number;
  objetivo: ObjetivoNutricional;
  metaLabel: string;
  explicacionObjetivo: string;
}

@Component({
  selector: 'app-nutricion',
  standalone: true,
  imports: [ReactiveFormsModule],
  templateUrl: './nutricion.component.html',
})
export class NutricionComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly nutricionService = inject(NutricionService);

  readonly guardando = signal(false);
  readonly errorMensaje = signal<string | null>(null);
  readonly resultado = signal<PlanNutricionalCalculado | null>(null);

  readonly nutricionForm = this.fb.nonNullable.group({
    peso: [75, [Validators.required, Validators.min(30), Validators.max(250)]],
    altura: [175, [Validators.required, Validators.min(100), Validators.max(240)]],
    edad: [26, [Validators.required, Validators.min(14), Validators.max(99)]],
    genero: ['Masculino' as 'Masculino' | 'Femenino', [Validators.required]],
    objetivo: ['mantenimiento' as ObjetivoNutricional, [Validators.required]],
  });

  ngOnInit(): void {
    this.nutricionService.getBiometria().subscribe({
      next: (bio) => {
        const generoNormalizado: 'Masculino' | 'Femenino' =
          bio.genero && bio.genero.toLowerCase().startsWith('fem')
            ? 'Femenino'
            : 'Masculino';

        this.nutricionForm.patchValue({
          peso: bio.peso ?? 75,
          altura: bio.altura ?? 175,
          edad: bio.edad ?? 26,
          genero: generoNormalizado,
        });
      },
    });
  }

  calcular(): void {
    this.errorMensaje.set(null);

    if (this.nutricionForm.invalid) {
      this.nutricionForm.markAllAsTouched();
      this.errorMensaje.set(
        'Verifica los rangos permitidos: Peso (30–250 kg), Altura (100–240 cm) y Edad (14–99 años).'
      );
      return;
    }

    const { peso, altura, edad, genero, objetivo } = this.nutricionForm.getRawValue();
    const edadInt = Math.round(Number(edad));
    const pesoNum = Number(peso);
    const alturaNum = Number(altura);

    this.guardando.set(true);

    this.nutricionService
      .actualizarBiometria({
        peso: pesoNum,
        altura: alturaNum,
        edad: edadInt,
        genero,
      })
      .subscribe({
        next: () => {
          this.guardando.set(false);
          this.resultado.set(this.calcularPlan(pesoNum, alturaNum, edadInt, genero, objetivo));
        },
        error: (err: HttpErrorResponse) => {
          this.guardando.set(false);
          const apiErr = err.error as Partial<ApiErrorResponse> | undefined;
          this.errorMensaje.set(
            apiErr?.message || 'No se pudieron sincronizar tus datos biométricos.'
          );
        },
      });
  }

  private calcularPlan(
    peso: number,
    altura: number,
    edad: number,
    genero: 'Masculino' | 'Femenino',
    objetivo: ObjetivoNutricional
  ): PlanNutricionalCalculado {
    const bmr =
      genero === 'Masculino'
        ? 88.362 + 13.397 * peso + 4.799 * altura - 5.677 * edad
        : 447.593 + 9.247 * peso + 3.098 * altura - 4.33 * edad;

    const caloriasMantenimiento = Math.round(bmr * 1.45);

    let caloriasObjetivo = caloriasMantenimiento;
    let metaLabel = 'Meta: Mantenimiento / Recomposición';
    let explicacionObjetivo =
      'Consumo de equilibrio energético para sostener peso corporal y optimizar el rendimiento atlético.';

    if (objetivo === 'deficit') {
      caloriasObjetivo = Math.round(caloriasMantenimiento - 400);
      metaLabel = 'Meta: Definición (-400 kcal)';
      explicacionObjetivo =
        'Déficit calórico de -400 kcal para optimizar la pérdida de grasa corporal preservando la masa magra.';
    } else if (objetivo === 'superavit') {
      caloriasObjetivo = Math.round(caloriasMantenimiento + 350);
      metaLabel = 'Meta: Volumen Muscular (+350 kcal)';
      explicacionObjetivo =
        'Superávit calórico de +350 kcal para potenciar la síntesis proteica y el desarrollo muscular.';
    }

    const factorProteina = objetivo === 'deficit' ? 2.2 : 2.0;
    const gramosProteina = Math.round(peso * factorProteina);
    const caloriasProteina = gramosProteina * 4;

    const gramosGrasas = Math.round(peso * 0.85);
    const caloriasGrasas = gramosGrasas * 9;

    let caloriasCarbohidratos = caloriasObjetivo - (caloriasProteina + caloriasGrasas);
    if (caloriasCarbohidratos < 0) {
      caloriasCarbohidratos = Math.round(caloriasObjetivo * 0.25);
    }
    const gramosCarbohidratos = Math.round(caloriasCarbohidratos / 4);

    return {
      peso,
      altura,
      bmr: Math.round(bmr),
      caloriasMantenimiento,
      caloriasObjetivo,
      gramosProteina,
      caloriasProteina,
      factorProteina,
      gramosGrasas,
      caloriasGrasas,
      gramosCarbohidratos,
      caloriasCarbohidratos,
      objetivo,
      metaLabel,
      explicacionObjetivo,
    };
  }
}
